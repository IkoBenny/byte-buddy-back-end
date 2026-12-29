package com.buddy;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.empty;
import static com.mongodb.client.model.Filters.regex;

import java.util.regex.Pattern;

import org.bson.conversions.Bson;

/** Forgiving name searches: any capitals, from the start of any word. */
final class NameFilter {
	private NameFilter() {
	}

	/** "pist" matches "Detroit Pistons", but "troit" does not. */
	static Pattern pattern(String text) {
		return Pattern.compile("\\b" + Pattern.quote(text.trim()), Pattern.CASE_INSENSITIVE);
	}

	/** Adds a search to a filter, unless the text was left blank. */
	static Bson narrow(Bson filter, String field, String text) {
		if (text == null || text.isBlank()) {
			return filter;
		}
		Bson matches = regex(field, pattern(text));
		return filter.equals(empty()) ? matches : and(filter, matches);
	}
}
