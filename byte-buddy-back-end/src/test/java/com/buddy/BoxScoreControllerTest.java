package com.buddy;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BoxScoreControllerTest {
	private final BoxScoreService service = mock(BoxScoreService.class);
	private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new BoxScoreController(service)).build();

	@Test
	void filtersAreOptional() throws Exception {
		mvc.perform(get("/boxscores")).andExpect(status().isOk());
		verify(service).findGames(null, null);
	}

	@Test
	void passesTeamAndDate() throws Exception {
		LocalDate date = LocalDate.of(2026, 12, 27);
		when(service.findGames("DET", date)).thenReturn(List.of(new Document("_id", "401910201")));
		mvc.perform(get("/boxscores").param("team", "DET").param("date", "2026-12-27"))
				.andExpect(jsonPath("$[0]._id").value("401910201"));
	}

	@Test
	void rejectsABadDate() throws Exception {
		mvc.perform(get("/boxscores").param("date", "yesterday")).andExpect(status().isBadRequest());
	}

	@Test
	void unknownGameIsNotFound() throws Exception {
		mvc.perform(get("/boxscores/123")).andExpect(status().isNotFound());
	}
}
