package com.buddy;

import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.bson.Document;

import com.buddy.ScoutingReport.StoredNote;

/** When betBytes were saved, overall and for each team. The UI groups them by day. */
public record ActivityReport(List<Date> saved, List<Team> teams) {
	/** saved is empty for a team with no betBytes. */
	public record Team(String name, List<Date> saved) {
	}

	static ActivityReport build(Collection<String> teamNames, List<StoredNote> notes) {
		return new ActivityReport(
				notes.stream().map(ActivityReport::savedAt).sorted().toList(),
				teamNames.stream().sorted().distinct()
						.map(name -> new Team(name, notes.stream()
								.filter(note -> note.isAbout(name)).map(ActivityReport::savedAt).sorted().toList()))
						.toList());
	}

	/** MongoDB records the time inside each new note's _id. */
	private static Date savedAt(StoredNote note) {
		Document document = note.document();
		return document.getObjectId("_id").getDate();
	}
}
