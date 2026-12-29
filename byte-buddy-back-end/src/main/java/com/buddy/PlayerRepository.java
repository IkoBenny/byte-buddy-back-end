package com.buddy;

import static com.buddy.NameFilter.narrow;
import static com.mongodb.client.model.Filters.empty;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;

import static com.mongodb.client.model.Filters.*;

@Repository
public class PlayerRepository {
    private static final int MAX_NOTES = 100;
    private String collectionName = "betBytePlayersNba";
    private String databaseName ="bet-buddy";
    private final MongoCollection<Document> playerCollection;
    private final MongoDatabase db;
    
    public PlayerRepository(MongoClient mongoClient) {    	
        this.db = mongoClient.getDatabase(databaseName);
        this.playerCollection = db.getCollection(collectionName);
    }
    
    /** Also adds the new _id, which records when the note was saved. */
    public void save(Document document) {
        playerCollection.insertOne(document);
    }

    /** The newest matching notes. Blank searches match everything. */
    public List<Document> find(String team, String player) {
        Bson filter = narrow(narrow(empty(), "team", team), "player", player);
        return playerCollection.find(filter)
                .sort(Sorts.descending("_id"))
                .limit(MAX_NOTES)
                .into(new ArrayList<>());
    }

    public List<Document> getDocumentsByDate(int day, int month, int year) {
		List<Document> documents = new ArrayList<>();
		ZoneId zone = ZoneId.systemDefault();
		LocalDate date = LocalDate.of(year, month, day);
		
	    Instant startInstant = date.atStartOfDay(zone).toInstant();
	    Instant endInstant = date.plusDays(1).atStartOfDay(zone).toInstant();
	    

	    ObjectId startId = new ObjectId(Date.from(startInstant));
	    ObjectId endId = new ObjectId(Date.from(endInstant));
		
	    documents = playerCollection.find(and(
                gte("_id", startId),
                lt("_id", endId)
        )).into(new ArrayList<>());
	    
	    return documents;
    }
    

}
