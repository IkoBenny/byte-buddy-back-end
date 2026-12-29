package com.buddy;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.empty;
import static com.mongodb.client.model.Filters.regex;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bson.conversions.Bson;

/**
 * Forgiving name searches: any capitals, from the start of any word, and ignoring
 * spaces and punctuation, which dictation often changes.
 */
final class NameFilter {
	private NameFilter() {
	}

	private static final String GAP = "[^\\p{L}\\p{N}]*";

	/**
	 * "pist" matches "Detroit Pistons", but "troit" does not. "jb" matches "J.B.",
	 * and "trail blazers" matches "TrailBlazers".
	 */
	static Pattern pattern(String text) {
		String letters = text.replaceAll("[^\\p{L}\\p{N}]", "");
		String name = letters.isEmpty() ? Pattern.quote(text.trim())
				: letters.codePoints().mapToObj(Character::toString).collect(Collectors.joining(GAP));
		return Pattern.compile("\\b" + name, Pattern.CASE_INSENSITIVE);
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
