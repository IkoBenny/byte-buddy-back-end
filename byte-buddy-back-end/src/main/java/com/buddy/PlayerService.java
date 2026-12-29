package com.buddy;

import java.util.List;

import org.bson.Document;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {
	PlayerRepository playerRepository;

	public PlayerService(PlayerRepository playerRepository) {
		this.playerRepository = playerRepository;
	}
	
	public Document save(BetByteRequest request) {
		Document document = request.toPlayerDocument();
		playerRepository.save(document);
		return document;
	}

	public List<Document> find(String team, String player) {
		return playerRepository.find(team, player);
	}
	
	public List<Document> getDocumentsByDate(int day, int month, int year) {
		List<Document> documents = playerRepository.getDocumentsByDate(day, month, year);
		return documents;
	}
}
