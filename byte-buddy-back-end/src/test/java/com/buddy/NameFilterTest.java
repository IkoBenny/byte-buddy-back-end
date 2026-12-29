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
	void treatsSymbolsAsPlainText() {
		assertFalse(matches(".*", "Detroit Pistons"));
	}
}
