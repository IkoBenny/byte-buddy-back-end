package com.buddy;

import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import org.bson.Document;

import com.buddy.ScoutingReport.StoredNote;

/** When betBytes were saved, overall and for each team. The UI groups them by day. */
public record ActivityReport(List<Date> saved, List<Team> teams) {
	/** notes is empty for a team with no betBytes, and otherwise in the order saved. */
	public record Team(String name, List<Note> notes) {
	}

	/** date is the day the note is about, if one was picked. saved is when it was submitted. */
	public record Note(String date, Date saved) {
	}

	static ActivityReport build(Collection<String> teamNames, List<StoredNote> notes) {
		return new ActivityReport(
				notes.stream().map(ActivityReport::savedAt).sorted().toList(),
				teamNames.stream().sorted().distinct()
						.map(name -> new Team(name, notes.stream()
								.filter(note -> note.isAbout(name))
								.map(note -> new Note(note.document().getString("date"), savedAt(note)))
								.sorted(Comparator.comparing(Note::saved)).toList()))
						.toList());
	}

	/** MongoDB records the time inside each new note's _id. */
	private static Date savedAt(StoredNote note) {
		Document document = note.document();
		return document.getObjectId("_id").getDate();
	}
}
