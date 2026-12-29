package com.buddy;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only history of when betBytes were saved. */
@CrossOrigin(origins = "*")
@RestController
public class ActivityController {
	private final ScoutingRepository scoutingRepository;

	public ActivityController(ScoutingRepository scoutingRepository) {
		this.scoutingRepository = scoutingRepository;
	}

	@GetMapping("/activity")
	public ActivityReport getActivity() {
		return ActivityReport.build(scoutingRepository.findTeamNames(), scoutingRepository.findNotes());
	}
}
