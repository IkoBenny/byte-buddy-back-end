package com.buddy;

import static com.buddy.NameFilter.narrow;
import static com.mongodb.client.model.Filters.empty;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.springframework.stereotype.Repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;

@Repository
public class TeamRepository {
    private static final int MAX_NOTES = 100;
    private String collectionName = "betByteTeamsNba";
    private String databaseName ="bet-buddy";
    
    private final MongoCollection<Document> teamCollection;
    
    public TeamRepository(MongoClient mongoClient) {
        MongoDatabase db = mongoClient.getDatabase(databaseName);
        this.teamCollection = db.getCollection(collectionName);
    }
    
    /** Also adds the new _id, which records when the note was saved. */
    public void save(Document document) {
        teamCollection.insertOne(document);
    }

    /** The newest matching notes. A blank search matches everything. */
    public List<Document> find(String team) {
        return teamCollection.find(narrow(empty(), "team", team))
                .sort(Sorts.descending("_id"))
                .limit(MAX_NOTES)
                .into(new ArrayList<>());
    }
}
