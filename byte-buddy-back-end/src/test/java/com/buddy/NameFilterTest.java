package com.buddy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NameFilterTest {
	private static boolean matches(String search, String name) {
		return NameFilter.pattern(search).matcher(name).find();
	}

	@Test
	void matchesFromTheStartOfAnyWord() {
		assertTrue(matches("pist", "Detroit Pistons"));
		assertTrue(matches(" Bickerstaff ", "J.B. Bickerstaff"));
		assertTrue(matches("J.B. Bickerstaff", "J.B. Bickerstaff"));
		assertTrue(matches("Portland", "Portland TrailBlazers"));
		assertFalse(matches("troit", "Detroit Pistons"));
	}

	@Test
	void ignoresSpacesAndPunctuation() {
		assertTrue(matches("Shai Gilgeous Alexander", "Shai Gilgeous-Alexander"));
		assertTrue(matches("JB Bickerstaff", "J.B. Bickerstaff"));
		assertTrue(matches("Royce ONeale.", "Royce O'Neale"));
		assertTrue(matches("Portland Trail Blazers", "Portland TrailBlazers"));
		assertTrue(matches("trailblazers", "Portland Trail Blazers"));
		assertFalse(matches("Jalen Brown", "Jaylen Brown"));
	}

	@Test
	void treatsSymbolsAsPlainText() {
		assertFalse(matches(".*", "Detroit Pistons"));
	}
}
