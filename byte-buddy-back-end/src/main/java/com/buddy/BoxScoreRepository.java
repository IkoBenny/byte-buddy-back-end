package com.buddy;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.empty;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.or;
import static com.mongodb.client.model.Filters.regex;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.stereotype.Repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;

@Repository
public class BoxScoreRepository {
	static final int MAX_GAMES = 100;

	private final MongoCollection<Document> games;

	public BoxScoreRepository(MongoClient mongoClient) {
		this.games = mongoClient.getDatabase("bet-buddy").getCollection("gamesNba");
	}

	/** The newest matching games, without player stats. */
	public List<Document> findGames(String team, LocalDate date) {
		Bson filter = empty();
		if (team != null && !team.isBlank()) {
			filter = and(filter, or(playedAs("away", team.trim()), playedAs("home", team.trim())));
		}
		if (date != null) {
			filter = and(filter, eq("date", date.toString()));
		}
		return games.find(filter)
				.projection(Projections.exclude("away.players", "home.players"))
				.sort(Sorts.descending("start_utc", "_id"))
				.limit(MAX_GAMES)
				.into(new ArrayList<>());
	}

	public Document findGame(String id) {
		return games.find(eq("_id", id)).first();
	}

	/** Matches "DET", or the start of any word in "Detroit Pistons". */
	private static Bson playedAs(String side, String team) {
		Pattern name = Pattern.compile("\\b" + Pattern.quote(team), Pattern.CASE_INSENSITIVE);
		return or(eq(side + ".abbrev", team.toUpperCase(Locale.ROOT)), regex(side + ".name", name));
	}
}
