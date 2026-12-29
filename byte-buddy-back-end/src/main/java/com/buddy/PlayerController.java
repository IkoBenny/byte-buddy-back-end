package com.buddy;

import java.util.List;

import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class PlayerController {
	
	PlayerService playerService;	
    public PlayerController(PlayerService playerService) {
		this.playerService = playerService;
	}

	// With nothing to search for, returns the newest notes.
	@CrossOrigin(origins = "*")
	@GetMapping("/players")
    public List<Document> getPlayers(@RequestParam(required = false, name="team") String team,
    		@RequestParam(required = false, name="player") String player) {
        return playerService.find(team, player);
    }
	
	@CrossOrigin(origins = "*")
	@GetMapping("/players/date")
    public List<Document> getByteWithDate(@RequestParam(required = true, name="day") int day,
    		@RequestParam(required = true, name="month") int month,
    		@RequestParam(required = true, name="year") int year) {
        return playerService.getDocumentsByDate(day, month, year);
    }

	// No @CrossOrigin here: only the UI served by this app may save.
	@PostMapping(path = "/players", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
    public Document postPlayers(@RequestBody BetByteRequest request) {
        return playerService.save(request);
    }
	
	@PutMapping("/players")
    public String putPlayers() {
        return "PUT /players";
    }
	
	@DeleteMapping("/players")
    public String deletePlayers() {
        return "DELETE /players";
    }
}
