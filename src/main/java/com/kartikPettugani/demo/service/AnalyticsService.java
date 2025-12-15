package com.kartikPettugani.demo.service;

import com.mongodb.client.MongoClient;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    @Autowired
    private MongoTemplate template;

    // Count rides grouped by status
    public List<Document> statusSummary() {
        GroupOperation group = group("status").count().as("count");
        Aggregation agg = newAggregation(group);
        return template.aggregate(agg, "rides", Document.class).getMappedResults();
    }

    // Count rides per createdDate
    public List<Document> ridesPerDay() {
        GroupOperation group = group("createdDate").count().as("total");
        SortOperation sort = sort(Sort.Direction.ASC, "_id");
        Aggregation agg = newAggregation(group, sort);
        return template.aggregate(agg, "rides", Document.class).getMappedResults();
    }

    public Document driverSummary(String driverId) {

        MatchOperation match = match(Criteria.where("driverId").is(driverId));

        GroupOperation group = group("driverId")
                .count().as("rideCount")
                .sum("fare").as("totalFare")
                .avg("fare").as("avgFare");

        Aggregation agg = newAggregation(match, group);

        return template.aggregate(agg, "rides", Document.class).getUniqueMappedResult();
    }


    // 12) User spending: total spent + completed rides
    public Document userSpending(String userId) {
        MatchOperation match = match(Criteria.where("userId").is(userId).and("status").is("COMPLETED"));
        GroupOperation group = group("userId")
                .count().as("completedRides")
                .sum("fare").as("totalSpent");

        Aggregation agg = newAggregation(match, group);
        return template.aggregate(agg, "rides", Document.class).getUniqueMappedResult();
    }

}
