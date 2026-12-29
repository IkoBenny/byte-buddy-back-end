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
public class GameController {
	
	GameService gameService;
    public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	// With nothing to search for, returns the newest notes.
	@CrossOrigin(origins = "*")
	@GetMapping("/games")
    public List<Document> getGames(@RequestParam(required = false, name="away") String away,
    		@RequestParam(required = false, name="home") String home) {
        return gameService.find(away, home);
    }
	
	// No @CrossOrigin here: only the UI served by this app may save.
	@PostMapping(path = "/games", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
    public Document postGames(@RequestBody BetByteRequest request) {
        return gameService.save(request);
    }
	
	@PutMapping("/games")
    public String putGames() {
        return "PUT /games";
    }
	
	@DeleteMapping("/games")
    public String deleteGames() {
        return "DELETE /games";
    }
}
