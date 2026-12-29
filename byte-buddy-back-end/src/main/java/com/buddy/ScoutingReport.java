package com.buddy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;

import org.bson.Document;

/**
 * What the saved games and betBytes say about each team that has betBytes.
 * Averages use one regular season, so playoff opponents don't skew them.
 */
public record ScoutingReport(Integer season, boolean ranked, List<Season> seasons, List<Team> teams) {
	static final int LEAGUE_SIZE = 30;
	/** Teams are ranked only once every team has this many saved games. */
	static final int MIN_GAMES = 3;
	static final int RECENT_GAMES = 5;
	private static final int REGULAR_SEASON = 2;

	/** year is the one the season ends in: 2025 is 2024-25. */
	public record Season(int year, int games) {
	}

	public record Team(String name, String abbrev, int games, int wins, List<Result> recent,
			List<Stat> stats, List<Note> notes) {
	}

	public record Result(String id, String date, boolean regularSeason, boolean home, String opponent,
			int score, int opponentScore) {
	}

	/** Rank 1 is always the best, and is null when the league can't be ranked. */
	public record Stat(String name, double value, double leagueAverage, Integer rank) {
	}

	/** date is the day the note is about, if one was picked. saved is when it was submitted. */
	public record Note(String kind, String about, String betByte, String date, Date saved) {
	}

	/** A note as stored, with the kind of note it is. */
	record StoredNote(String kind, Document document) {
		/** A game note is about both teams. */
		boolean isAbout(String espnTeam) {
			return sameTeam(espnTeam, document.getString("team"))
					|| sameTeam(espnTeam, document.getString("away"))
					|| sameTeam(espnTeam, document.getString("home"));
		}
	}

	/**
	 * @param games newest first
	 * @param season the season to average, or null for the newest that can be ranked
	 */
	static ScoutingReport build(List<Document> games, List<StoredNote> notes, Integer season) {
		Map<Integer, Map<String, Totals>> bySeason = new TreeMap<>(Comparator.reverseOrder());
		Map<Integer, Integer> gameCounts = new TreeMap<>(Comparator.reverseOrder());
		Map<String, Document> teams = new TreeMap<>();
		for (Document game : games) {
			Document away = game.get("away", Document.class);
			Document home = game.get("home", Document.class);
			teams.putIfAbsent(away.getString("name"), away);
			teams.putIfAbsent(home.getString("name"), home);
			if (isRegularSeason(game)) {
				int year = seasonOf(game.getString("date"));
				gameCounts.merge(year, 1, Integer::sum);
				Map<String, Totals> totals = bySeason.computeIfAbsent(year, y -> new TreeMap<>());
				totals.computeIfAbsent(away.getString("name"), n -> new Totals()).add(away, home);
				totals.computeIfAbsent(home.getString("name"), n -> new Totals()).add(home, away);
			}
		}

		Integer year = season != null ? season : bySeason.keySet().stream()
				.filter(y -> canRank(bySeason.get(y))).findFirst()
				.orElse(bySeason.keySet().stream().findFirst().orElse(null));
		Map<String, Totals> league = year == null ? Map.of() : bySeason.getOrDefault(year, Map.of());
		boolean ranked = canRank(league);

		List<Team> reports = new ArrayList<>();
		teams.forEach((name, team) -> {
			List<Note> teamNotes = notesFor(name, notes);
			if (!teamNotes.isEmpty()) {
				Totals totals = league.getOrDefault(name, new Totals());
				reports.add(new Team(name, team.getString("abbrev"), totals.games, totals.wins,
						recentResults(name, games), stats(totals, league, ranked), teamNotes));
			}
		});
		List<Season> seasons = gameCounts.entrySet().stream()
				.map(e -> new Season(e.getKey(), e.getValue())).toList();
		return new ScoutingReport(year, ranked, seasons, reports);
	}

	/** Seasons start in the fall, so October 2026 is in the season ending in 2027. */
	static int seasonOf(String date) {
		LocalDate day = LocalDate.parse(date);
		return day.getMonthValue() >= 9 ? day.getYear() + 1 : day.getYear();
	}

	/** Notes spell some teams differently from ESPN: "TrailBlazers", "Los Angeles Clippers". */
	static boolean sameTeam(String espnName, String noteName) {
		if (noteName == null) {
			return false;
		}
		String espn = letters(espnName).replaceFirst("^la(?=clippers)", "losangeles");
		String note = letters(noteName).replaceFirst("^la(?=clippers|lakers)", "losangeles");
		// A nickname such as "Nets" is enough, but nothing shorter.
		return note.length() >= 4 && espn.endsWith(note);
	}

	private static String letters(String name) {
		return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	private static boolean isRegularSeason(Document game) {
		return Integer.valueOf(REGULAR_SEASON).equals(game.getInteger("season_type"));
	}

	private static boolean canRank(Map<String, Totals> league) {
		return league.size() == LEAGUE_SIZE && league.values().stream().allMatch(t -> t.games >= MIN_GAMES);
	}

	private static List<Result> recentResults(String name, List<Document> games) {
		List<Result> results = new ArrayList<>();
		for (Document game : games) {
			Document away = game.get("away", Document.class);
			Document home = game.get("home", Document.class);
			boolean atHome = name.equals(home.getString("name"));
			if (atHome || name.equals(away.getString("name"))) {
				Document team = atHome ? home : away;
				Document opponent = atHome ? away : home;
				results.add(new Result(game.getString("_id"), game.getString("date"), isRegularSeason(game), atHome,
						opponent.getString("name"), team.getInteger("score"), opponent.getInteger("score")));
			}
			if (results.size() == RECENT_GAMES) {
				break;
			}
		}
		return results;
	}

	private static List<Stat> stats(Totals team, Map<String, Totals> league, boolean ranked) {
		if (team.games == 0) {
			return List.of();
		}
		return List.of(
				stat("Rebounds", team, league, ranked, true, t -> t.perGame(t.rebounds)),
				stat("Rebounds allowed", team, league, ranked, false, t -> t.perGame(t.opponentRebounds)),
				stat("Share of all rebounds (%)", team, league, ranked, true,
						t -> 100.0 * t.rebounds / (t.rebounds + t.opponentRebounds)),
				stat("Offensive rebounds", team, league, ranked, true, t -> t.perGame(t.offensive)),
				stat("Defensive rebounds", team, league, ranked, true, t -> t.perGame(t.defensive)),
				stat("Points", team, league, ranked, true, t -> t.perGame(t.points)),
				stat("Points allowed", team, league, ranked, false, t -> t.perGame(t.opponentPoints)));
	}

	private static Stat stat(String name, Totals team, Map<String, Totals> league, boolean ranked,
			boolean highIsGood, ToDoubleFunction<Totals> read) {
		double value = read.applyAsDouble(team);
		double average = league.values().stream().mapToDouble(read).average().orElse(value);
		long better = league.values().stream().mapToDouble(read)
				.filter(other -> highIsGood ? other > value : other < value).count();
		return new Stat(name, value, average, ranked ? (int) better + 1 : null);
	}

	private static List<Note> notesFor(String team, List<StoredNote> notes) {
		return notes.stream()
				.filter(n -> n.isAbout(team))
				.sorted(Comparator.comparing((StoredNote n) -> n.document().getObjectId("_id")).reversed())
				.map(n -> new Note(n.kind(), about(n.document()), n.document().getString("betByte"),
						n.document().getString("date"), n.document().getObjectId("_id").getDate()))
				.toList();
	}

	private static String about(Document note) {
		if (note.getString("away") != null) {
			return note.getString("away") + " at " + note.getString("home");
		}
		for (String field : List.of("player", "coach", "team")) {
			if (note.getString(field) != null) {
				return note.getString(field);
			}
		}
		return "";
	}

	/** One team's regular season so far. */
	private static final class Totals {
		int games;
		int wins;
		int points;
		int opponentPoints;
		int rebounds;
		int opponentRebounds;
		int offensive;
		int defensive;

		void add(Document team, Document opponent) {
			games++;
			points += team.getInteger("score");
			opponentPoints += opponent.getInteger("score");
			if (team.getInteger("score") > opponent.getInteger("score")) {
				wins++;
			}
			rebounds += sum(team, "reb");
			opponentRebounds += sum(opponent, "reb");
			offensive += sum(team, "oreb");
			defensive += sum(team, "dreb");
		}

		double perGame(int total) {
			return (double) total / games;
		}

		private static int sum(Document team, String stat) {
			return team.getList("players", Document.class).stream()
					.map(player -> player.get("stats", Document.class))
					.filter(stats -> stats != null)
					.mapToInt(stats -> stats.getInteger(stat)).sum();
		}
	}
}
