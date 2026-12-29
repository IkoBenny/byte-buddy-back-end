package com.buddy;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Read-only scouting reports for the teams that have betBytes. */
@CrossOrigin(origins = "*")
@RestController
public class ScoutingController {
	private final ScoutingRepository scoutingRepository;

	public ScoutingController(ScoutingRepository scoutingRepository) {
		this.scoutingRepository = scoutingRepository;
	}

	/** season is the year it ends in, such as 2025 for 2024-25. */
	@GetMapping("/scouting")
	public ScoutingReport getScouting(@RequestParam(required = false, name = "season") Integer season) {
		return ScoutingReport.build(scoutingRepository.findGames(), scoutingRepository.findNotes(), season);
	}
}
