package com.kartikPettugani.demo.controller;

import com.kartikPettugani.demo.dto.CreateRideRequest;
import com.kartikPettugani.demo.model.Ride;
import com.kartikPettugani.demo.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {
    @Autowired
    private RideService rideService;

    @PostMapping("/rides")
    public ResponseEntity<Ride> createRide(@Valid @RequestBody CreateRideRequest request) {
        return ResponseEntity.ok(rideService.createRide(request));
    }

    @GetMapping("/user/rides")
    public ResponseEntity<List<Ride>> getUserRides() {
        return ResponseEntity.ok(rideService.getUserRides());
    }

    @PostMapping("/rides/{id}/complete")
    public ResponseEntity<Ride> completeRide(@PathVariable String id) {
        return ResponseEntity.ok(rideService.completeRide(id));
    }

    @GetMapping("/driver/rides/requests")
    public ResponseEntity<List<Ride>> getPendingRides() {
        return ResponseEntity.ok(rideService.getPendingRides());
    }

    @PostMapping("/driver/rides/{id}/accept")
    public ResponseEntity<Ride> acceptRide(@PathVariable String id) {
        return ResponseEntity.ok(rideService.acceptRide(id));
    }

    @GetMapping("/rides/search")
    public List<Ride> search(@RequestParam String text) {
        return rideService.search(text);
    }

    @GetMapping("/rides/filter-date-range")
    public List<Ride> filterDate(@RequestParam LocalDate start,
                                 @RequestParam LocalDate end) {
        return rideService.filterDateRange(start, end);
    }

    @GetMapping("/rides/filter-distance")
    public List<Ride> filterDistance(@RequestParam double min,
                                     @RequestParam double max) {
        return rideService.filterDistance(min, max);
    }

    // 4) Sort by fare
    @GetMapping("/rides/sort")
    public List<Ride> sortByFare(@RequestParam(defaultValue = "asc") String order) {
        return rideService.sortByFare(order);
    }

    // 5) All rides for a given userId
    @GetMapping("/rides/user/{userId}")
    public List<Ride> ridesByUserId(@PathVariable String userId) {
        return rideService.getRidesByUserId(userId);
    }

    // 6) Rides for userId + status
    @GetMapping("/rides/user/{userId}/status/{status}")
    public List<Ride> ridesByUserAndStatus(@PathVariable String userId,
                                           @PathVariable String status) {
        return rideService.getRidesByUserAndStatus(userId, status);
    }

    // 7) Driver's active rides
    @GetMapping("/driver/{driverId}/active-rides")
    public List<Ride> driverActiveRides(@PathVariable String driverId) {
        return rideService.getActiveRidesForDriver(driverId);
    }

    // 8) Filter by status + keyword
    @GetMapping("/rides/filter-status")
    public List<Ride> filterStatus(@RequestParam String status,
                                   @RequestParam(required = false) String search) {
        return rideService.filterByStatusAndKeyword(status, search);
    }

    // 9) Advanced search + sort + pagination
    @GetMapping("/rides/advanced-search")
    public List<Ride> advancedSearch(@RequestParam(required = false) String search,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(defaultValue = "fare") String sort,
                                     @RequestParam(defaultValue = "asc") String order,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return rideService.advancedSearch(search, status, sort, order, page, size);
    }

    // 14) Rides for a specific date
    @GetMapping("/rides/date/{date}")
    public List<Ride> ridesByDate(@PathVariable LocalDate date) {
        return rideService.getRidesByDate(date);
    }




}
