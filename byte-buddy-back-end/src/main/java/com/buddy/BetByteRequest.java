package com.buddy;

import java.time.LocalDate;

import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** A note submitted from the UI. The date is optional and is the game's date. */
public record BetByteRequest(String team, String player, String coach, String away, String home,
		String betByte, LocalDate date) {
	static final int MAX_LENGTH = 5000;

	Document toPlayerDocument() {
		return finish(new Document("team", required("team", team))
				.append("player", required("player", player)));
	}

	Document toCoachDocument() {
		return finish(new Document("team", required("team", team))
				.append("coach", required("coach", coach)));
	}

	Document toGameDocument() {
		return finish(new Document("away", required("away", away))
				.append("home", required("home", home)));
	}

	Document toTeamDocument() {
		return finish(new Document("team", required("team", team)));
	}

	private Document finish(Document document) {
		document.append("betByte", required("betByte", betByte));
		if (date != null) {
			document.append("date", date.toString());
		}
		return document;
	}

	private static String required(String name, String value) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " is required");
		}
		if (value.length() > MAX_LENGTH) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " is too long");
		}
		return value.trim();
	}
}
