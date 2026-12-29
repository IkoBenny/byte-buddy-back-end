package com.buddy;

import java.time.LocalDate;
import java.util.List;

import org.bson.Document;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Read-only access to the games saved by the Python parser. */
@CrossOrigin(origins = "*")
@RestController
public class BoxScoreController {
	private final BoxScoreService boxScoreService;

	public BoxScoreController(BoxScoreService boxScoreService) {
		this.boxScoreService = boxScoreService;
	}

	@GetMapping("/boxscores")
	public List<Document> getBoxScores(
			@RequestParam(required = false, name = "team") String team,
			@RequestParam(required = false, name = "date")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return boxScoreService.findGames(team, date);
	}

	@GetMapping("/boxscores/{id}")
	public Document getBoxScore(@PathVariable("id") String id) {
		Document game = boxScoreService.findGame(id);
		if (game == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		return game;
	}
}
