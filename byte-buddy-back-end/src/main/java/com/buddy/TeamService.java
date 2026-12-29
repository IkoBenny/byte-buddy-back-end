package com.buddy;

import java.util.List;

import org.bson.Document;
import org.springframework.stereotype.Service;

@Service
public class TeamService {
	TeamRepository teamRepository;

	public TeamService(TeamRepository teamRepository) {
		this.teamRepository = teamRepository;
	}
	
	public Document save(BetByteRequest request) {
		Document document = request.toTeamDocument();
		teamRepository.save(document);
		return document;
	}

	public List<Document> find(String team) {
		return teamRepository.find(team);
	}
}
