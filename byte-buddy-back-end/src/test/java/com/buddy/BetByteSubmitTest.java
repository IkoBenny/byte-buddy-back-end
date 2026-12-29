package com.buddy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BetByteSubmitTest {
	private final PlayerRepository players = mock(PlayerRepository.class);
	private final TeamRepository teams = mock(TeamRepository.class);
	private final MockMvc mvc = MockMvcBuilders.standaloneSetup(
			new PlayerController(new PlayerService(players)),
			new TeamController(new TeamService(teams))).build();

	private Document savedPlayer() {
		ArgumentCaptor<Document> saved = ArgumentCaptor.forClass(Document.class);
		verify(players).save(saved.capture());
		return saved.getValue();
	}

	@Test
	void savesAPlayerNoteInTheExistingFormat() throws Exception {
		mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON).content(
				"{\"team\":\" Detroit Pistons \",\"player\":\"Cade Cunningham\",\"betByte\":\"Note\"}"))
				.andExpect(status().isCreated());
		assertEquals(new Document("team", "Detroit Pistons")
				.append("player", "Cade Cunningham").append("betByte", "Note"), savedPlayer());
	}

	@Test
	void keepsTheGameDateWhenGiven() throws Exception {
		mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON).content(
				"{\"team\":\"T\",\"player\":\"P\",\"betByte\":\"B\",\"date\":\"2026-12-27\"}"))
				.andExpect(status().isCreated());
		assertEquals("2026-12-27", savedPlayer().getString("date"));
	}

	@Test
	void savesATeamNote() throws Exception {
		mvc.perform(post("/teams").contentType(MediaType.APPLICATION_JSON)
				.content("{\"team\":\"Detroit Pistons\",\"betByte\":\"Note\"}"))
				.andExpect(status().isCreated());
		verify(teams).save(new Document("team", "Detroit Pistons").append("betByte", "Note"));
	}

	@Test
	void refusesIncompleteNotes() throws Exception {
		mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
				.content("{\"team\":\"T\",\"betByte\":\"B\"}")).andExpect(status().isBadRequest());
		mvc.perform(post("/teams").contentType(MediaType.APPLICATION_JSON)
				.content("{\"team\":\"T\",\"betByte\":\"  \"}")).andExpect(status().isBadRequest());
		verify(players, never()).save(any());
		verify(teams, never()).save(any());
	}
}
