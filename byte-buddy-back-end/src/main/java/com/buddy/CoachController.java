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
public class CoachController {
	CoachService coachService;
	
	public CoachController(CoachService coachService) {
		this.coachService = coachService;
	}

	// With nothing to search for, returns the newest notes.
	@CrossOrigin(origins = "*")
	@GetMapping("/coaches")
    public List<Document> getCoaches(@RequestParam(required = false, name="team") String team,
    		@RequestParam(required = false, name="coach") String coach) {
        return coachService.find(team, coach);
    }
	
	// No @CrossOrigin here: only the UI served by this app may save.
	@PostMapping(path = "/coaches", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
    public Document postCoaches(@RequestBody BetByteRequest request) {
        return coachService.save(request);
    }
	
	@PutMapping("/coaches")
    public String putCoaches() {
        return "PUT /coaches";
    }
	
	@DeleteMapping("/coaches")
    public String deleteCoaches() {
        return "DELETE /coaches";
    }
}
