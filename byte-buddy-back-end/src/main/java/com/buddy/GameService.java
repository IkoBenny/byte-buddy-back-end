package com.buddy;

import java.util.List;

import org.bson.Document;
import org.springframework.stereotype.Service;

@Service
public class GameService {
	GameRepository gameRepository;

	public GameService(GameRepository gameRepository) {
		this.gameRepository = gameRepository;
	}

	public List<Document> find(String away, String home) {
		return gameRepository.find(away, home);
	}

	public Document save(BetByteRequest request) {
		Document document = request.toGameDocument();
		gameRepository.save(document);
		return document;
	}
}
