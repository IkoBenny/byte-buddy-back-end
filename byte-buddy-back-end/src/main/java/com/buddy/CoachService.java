package com.buddy;

import java.util.List;

import org.bson.Document;
import org.springframework.stereotype.Service;

@Service
public class CoachService {
	CoachRepository coachRepository;

	public CoachService(CoachRepository coachRepository) {
		this.coachRepository = coachRepository;
	}

	public List<Document> find(String team, String coach) {
		return coachRepository.find(team, coach);
	}

	public Document save(BetByteRequest request) {
		Document document = request.toCoachDocument();
		coachRepository.save(document);
		return document;
	}
}
