package com.buddy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.buddy.ScoutingReport.Stat;
import com.buddy.ScoutingReport.StoredNote;

class ScoutingReportTest {
	private static Document side(String name, int score, int offensive, int defensive) {
		Document stats = new Document("reb", offensive + defensive).append("oreb", offensive).append("dreb", defensive);
		return new Document("name", name).append("abbrev", name.substring(0, 3)).append("score", score)
				.append("players", List.of(new Document("stats", stats), new Document("stats", null), new Document()));
	}

	private static Document game(String date, int type, Document away, Document home) {
		return new Document("_id", date + home.getString("name")).append("date", date)
				.append("season_type", type).append("away", away).append("home", home);
	}

	private static StoredNote note(String team) {
		return new StoredNote("Team", new Document("_id", new ObjectId()).append("team", team).append("betByte", "Note"));
	}

	/** Thirty teams; Team 01 rebounds best and Team 30 worst, over three games each. */
	private static List<Document> fullLeague() {
		List<Document> games = new ArrayList<>();
		for (int day = 3; day >= 1; day--) {
			for (int i = 1; i <= 30; i += 2) {
				games.add(game("2025-01-0" + day, 2, side("Team %02d".formatted(i), 100, 10, 60 - i),
						side("Team %02d".formatted(i + 1), 90, 10, 60 - i - 1)));
			}
		}
		return games;
	}

	private static Stat stat(ScoutingReport.Team team, String name) {
		return team.stats().stream().filter(s -> s.name().equals(name)).findFirst().orElseThrow();
	}

	@Test
	void ranksTheLeagueWithOneAsBest() {
		ScoutingReport report = ScoutingReport.build(fullLeague(), List.of(note("Team 02")), null);
		assertEquals(2025, report.season());
		assertTrue(report.ranked());
		assertEquals(1, report.teams().size());
		ScoutingReport.Team team = report.teams().get(0);
		assertEquals(3, team.games());
		assertEquals(0, team.wins());
		assertEquals(68.0, stat(team, "Rebounds").value());
		assertEquals(2, stat(team, "Rebounds").rank());
		assertEquals(54.5, stat(team, "Rebounds").leagueAverage(), 0.001);
		// Fewer allowed is better, and Team 01 is the best rebounder to face.
		assertEquals(30, stat(team, "Rebounds allowed").rank());
		assertEquals(16, stat(team, "Points allowed").rank());
	}

	@Test
	void averagesSkipPlayoffsButRecentResultsKeepThem() {
		List<Document> games = new ArrayList<>(fullLeague());
		games.add(0, game("2025-05-01", 3, side("Team 01", 80, 0, 0), side("Team 09", 99, 0, 0)));
		ScoutingReport.Team team = ScoutingReport.build(games, List.of(note("Team 01")), null).teams().get(0);
		assertEquals(3, team.games());
		assertEquals(4, team.recent().size());
		assertFalse(team.recent().get(0).regularSeason());
		assertEquals("Team 09", team.recent().get(0).opponent());
		assertEquals(80, team.recent().get(0).score());
	}

	@Test
	void doesNotRankAPartialLeague() {
		List<Document> games = List.of(game("2026-12-27", 2, side("Portland Trail Blazers", 97, 5, 30),
				side("Detroit Pistons", 104, 5, 35)));
		ScoutingReport report = ScoutingReport.build(games, List.of(note("Trail Blazers")), null);
		assertEquals(2027, report.season());
		assertFalse(report.ranked());
		assertNull(stat(report.teams().get(0), "Rebounds").rank());
	}

	@Test
	void defaultsToTheNewestSeasonThatCanBeRanked() {
		List<Document> games = new ArrayList<>(fullLeague());
		games.add(0, game("2026-12-27", 2, side("Team 01", 97, 5, 30), side("Team 02", 104, 5, 35)));
		assertEquals(2025, ScoutingReport.build(games, List.of(), null).season());
		assertEquals(2027, ScoutingReport.build(games, List.of(), 2027).season());
		assertTrue(ScoutingReport.build(games, List.of(note("Team 05")), 2027).teams().get(0).stats().isEmpty());
	}

	@Test
	void matchesTeamNamesAsWrittenInNotes() {
		assertTrue(ScoutingReport.sameTeam("Portland Trail Blazers", "Portland TrailBlazers"));
		assertTrue(ScoutingReport.sameTeam("Portland Trail Blazers", "Trail Blazers"));
		assertTrue(ScoutingReport.sameTeam("LA Clippers", "Los Angeles Clippers"));
		assertTrue(ScoutingReport.sameTeam("Los Angeles Lakers", "LA Lakers"));
		assertFalse(ScoutingReport.sameTeam("Los Angeles Lakers", "Los Angeles Clippers"));
		assertFalse(ScoutingReport.sameTeam("Brooklyn Nets", "ets"));
		assertFalse(ScoutingReport.sameTeam("Brooklyn Nets", null));
	}

	@Test
	void gameNotesCountForBothTeams() {
		StoredNote note = new StoredNote("Game", new Document("_id", new ObjectId())
				.append("away", "Team 01").append("home", "Team 02").append("betByte", "Note").append("date", "2026-12-16"));
		ScoutingReport report = ScoutingReport.build(fullLeague(), List.of(note), null);
		assertEquals(2, report.teams().size());
		assertEquals("Team 01 at Team 02", report.teams().get(1).notes().get(0).about());
		assertEquals("2026-12-16", report.teams().get(1).notes().get(0).date());
	}

	@Test
	void servesTheReport() throws Exception {
		ScoutingRepository repository = mock(ScoutingRepository.class);
		when(repository.findGames()).thenReturn(fullLeague());
		when(repository.findNotes()).thenReturn(List.of(note("Team 01")));
		MockMvcBuilders.standaloneSetup(new ScoutingController(repository)).build()
				.perform(get("/scouting")).andExpect(status().isOk())
				.andExpect(jsonPath("$.teams[0].stats[0].rank").value(1))
				.andExpect(jsonPath("$.teams[0].notes[0].betByte").value("Note"));
	}
}
