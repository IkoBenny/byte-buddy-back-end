package com.buddy;

import java.time.LocalDate;
import java.util.List;

import org.bson.Document;
import org.springframework.stereotype.Service;

@Service
public class BoxScoreService {
	private final BoxScoreRepository boxScoreRepository;

	public BoxScoreService(BoxScoreRepository boxScoreRepository) {
		this.boxScoreRepository = boxScoreRepository;
	}

	public List<Document> findGames(String team, LocalDate date) {
		return boxScoreRepository.findGames(team, date);
	}

	public Document findGame(String id) {
		return boxScoreRepository.findGame(id);
	}
}
