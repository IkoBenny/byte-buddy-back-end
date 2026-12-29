package com.buddy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.bson.Document;
import org.springframework.stereotype.Repository;

import com.buddy.ScoutingReport.StoredNote;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;

@Repository
public class ScoutingRepository {
	private static final Map<String, String> NOTE_COLLECTIONS = Map.of(
			"Player", "betBytePlayersNba",
			"Team", "betByteTeamsNba",
			"Game", "betByteGamesNba",
			"Coach", "betByteCoachesNba");

	private final MongoDatabase database;

	public ScoutingRepository(MongoClient mongoClient) {
		this.database = mongoClient.getDatabase("bet-buddy");
	}

	/** Every saved game, newest first, with only the fields the report reads. */
	public List<Document> findGames() {
		List<String> fields = new ArrayList<>(List.of("date", "season_type"));
		for (String side : List.of("away.", "home.")) {
			for (String field : List.of("name", "abbrev", "score", "players.stats.reb", "players.stats.oreb",
					"players.stats.dreb")) {
				fields.add(side + field);
			}
		}
		return database.getCollection("gamesNba").find()
				.projection(Projections.include(fields))
				.sort(Sorts.descending("start_utc", "_id"))
				.into(new ArrayList<>());
	}

	/** Every team in the saved games, as ESPN names them. */
	public Set<String> findTeamNames() {
		Set<String> names = new TreeSet<>();
		for (String side : List.of("away.name", "home.name")) {
			database.getCollection("gamesNba").distinct(side, String.class).into(names);
		}
		return names;
	}

	public List<StoredNote> findNotes() {
		List<StoredNote> notes = new ArrayList<>();
		NOTE_COLLECTIONS.forEach((kind, collection) -> database.getCollection(collection).find()
				.forEach(note -> notes.add(new StoredNote(kind, note))));
		return notes;
	}
}
