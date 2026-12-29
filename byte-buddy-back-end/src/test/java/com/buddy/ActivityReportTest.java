package com.buddy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.buddy.ScoutingReport.StoredNote;

class ActivityReportTest {
	private static final Date EARLY = new Date(1_767_000_000_000L);
	private static final Date LATE = new Date(1_798_000_000_000L);

	private static final List<StoredNote> NOTES = List.of(
			new StoredNote("Game", new Document("_id", new ObjectId(LATE))
					.append("away", "Portland TrailBlazers").append("home", "Detroit Pistons")
					.append("date", "2026-12-11")),
			new StoredNote("Team", new Document("_id", new ObjectId(EARLY)).append("team", "Detroit Pistons")));

	@Test
	void listsSaveTimesOverallAndForEachTeam() {
		ActivityReport report = ActivityReport.build(
				Set.of("Portland Trail Blazers", "Detroit Pistons", "Miami Heat"), NOTES);
		// The game note counts once overall, but for both teams.
		assertEquals(List.of(EARLY, LATE), report.saved());
		ActivityReport.Note early = new ActivityReport.Note(null, EARLY);
		ActivityReport.Note late = new ActivityReport.Note("2026-12-11", LATE);
		assertEquals(List.of(
				new ActivityReport.Team("Detroit Pistons", List.of(early, late)),
				new ActivityReport.Team("Miami Heat", List.of()),
				new ActivityReport.Team("Portland Trail Blazers", List.of(late))), report.teams());
	}

	@Test
	void servesTheActivity() throws Exception {
		ScoutingRepository repository = mock(ScoutingRepository.class);
		when(repository.findTeamNames()).thenReturn(Set.of("Detroit Pistons"));
		when(repository.findNotes()).thenReturn(NOTES);
		MockMvcBuilders.standaloneSetup(new ActivityController(repository)).build()
				.perform(get("/activity")).andExpect(status().isOk())
				.andExpect(jsonPath("$.saved.length()").value(2))
				.andExpect(jsonPath("$.teams[0].name").value("Detroit Pistons"));
	}
}
