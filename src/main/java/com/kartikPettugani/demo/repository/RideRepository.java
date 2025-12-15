package com.kartikPettugani.demo.repository;

import com.kartikPettugani.demo.model.Ride;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface RideRepository extends MongoRepository<Ride, String> {
    List<Ride> findByStatus(String status);
    List<Ride> findByUserId(String userId);
    List<Ride> findByPickupLocationContainingIgnoreCaseOrDropLocationContainingIgnoreCase(String p, String d);
    List<Ride> findByCreatedDateBetween(LocalDate start, LocalDate end);
    List<Ride> findByDistanceKmBetween(double min, double max);
    List<Ride> findByUserIdAndStatus(String userId, String status);

    List<Ride> findByDriverIdAndStatus(String driverId, String status);

    List<Ride> findByCreatedDate(LocalDate date);




}
