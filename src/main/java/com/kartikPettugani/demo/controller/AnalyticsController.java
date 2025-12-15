package com.kartikPettugani.demo.controller;

import com.kartikPettugani.demo.service.AnalyticsService;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/status-summary")
    public List<Document> statusSummary() {
        return analyticsService.statusSummary();
    }

    @GetMapping("/rides-per-day")
    public List<Document> ridesPerDay() {
        return analyticsService.ridesPerDay();
    }
    // 11) Driver summary
    @GetMapping("/driver/{driverId}/summary")
    public Document driverSummary(@PathVariable String driverId) {
        return analyticsService.driverSummary(driverId);
    }

    // 12) User spending
    @GetMapping("/user/{userId}/spending")
    public Document userSpending(@PathVariable String userId) {
        return analyticsService.userSpending(userId);
    }

}
