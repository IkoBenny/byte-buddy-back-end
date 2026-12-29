package com.buddy;

import static com.buddy.NameFilter.narrow;
import static com.mongodb.client.model.Filters.empty;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.stereotype.Repository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;

@Repository
public class CoachRepository {
    private static final int MAX_NOTES = 100;
    private String collectionName = "betByteCoachesNba";
    private String databaseName ="bet-buddy";
	private final MongoCollection<Document> coachCollection;
	
    public CoachRepository(MongoClient mongoClient) {
        MongoDatabase db = mongoClient.getDatabase(databaseName);
        this.coachCollection = db.getCollection(collectionName);
    }

    /** The newest matching notes. Blank searches match everything. */
    public List<Document> find(String team, String coach) {
        Bson filter = narrow(narrow(empty(), "team", team), "coach", coach);
        return coachCollection.find(filter)
                .sort(Sorts.descending("_id"))
                .limit(MAX_NOTES)
                .into(new ArrayList<>());
    }

    /** Also adds the new _id, which records when the note was saved. */
    public void save(Document document) {
        coachCollection.insertOne(document);
    }
}
