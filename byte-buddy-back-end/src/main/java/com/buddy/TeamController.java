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
public class TeamController {
	TeamService teamService;
    public TeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	// With nothing to search for, returns the newest notes.
	@CrossOrigin(origins = "*")
	@GetMapping("/teams")
    public List<Document> getTeams(@RequestParam(required = false, name="team") String team) {
        return teamService.find(team);
    }
	
	// No @CrossOrigin here: only the UI served by this app may save.
	@PostMapping(path = "/teams", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
    public Document postTeams(@RequestBody BetByteRequest request) {
        return teamService.save(request);
    }
	
	@PutMapping("/teams")
    public String putTeams() {
        return "PUT /teams";
    }
	
	@DeleteMapping("/teams")
    public String deleteTeams() {
        return "DELETE /teams";
    }
}
