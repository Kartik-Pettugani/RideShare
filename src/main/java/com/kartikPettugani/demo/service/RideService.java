package com.kartikPettugani.demo.service;

import com.kartikPettugani.demo.dto.CreateRideRequest;
import com.kartikPettugani.demo.exception.NotFoundException;
import com.kartikPettugani.demo.model.Ride;
import com.kartikPettugani.demo.model.User;
import com.kartikPettugani.demo.repository.RideRepository;
import com.kartikPettugani.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {
    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserRepository userRepository;

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public Ride createRide(CreateRideRequest request) {
        User user = currentUser();

        Ride ride = new Ride();
        ride.setUserId(user.getId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());

        ride.setCreatedDate(LocalDate.now());
        ride.setDistanceKm(5.0); // temporary dummy distance
        ride.setFare(ride.getDistanceKm() * 10); // simple dummy fare

        return rideRepository.save(ride);
    }

    public List<Ride> getUserRides() {
        User user = currentUser();
        return rideRepository.findByUserId(user.getId());
    }

    public List<Ride> getPendingRides() {
        return rideRepository.findByStatus("REQUESTED");
    }

    public Ride acceptRide(String rideId) {
        User driver = currentUser();
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new NotFoundException("Ride not in REQUESTED state");
        }
        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");
        return rideRepository.save(ride);
    }

    public Ride completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new NotFoundException("Ride not in ACCEPTED state");
        }
        ride.setStatus("COMPLETED");
        return rideRepository.save(ride);
    }

    public List<Ride> search(String text) {
        return rideRepository.findByPickupLocationContainingIgnoreCaseOrDropLocationContainingIgnoreCase(text, text);
    }

    public List<Ride> filterDateRange(LocalDate start, LocalDate end) {
        return rideRepository.findByCreatedDateBetween(start, end);
    }

    public List<Ride> filterDistance(double min, double max) {
        return rideRepository.findByDistanceKmBetween(min, max);
    }
    // 4) Sort rides by fare (asc/desc)
    public List<Ride> sortByFare(String order) {
        Sort.Direction dir = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return rideRepository.findAll(Sort.by(dir, "fare"));
    }

    // 5) All rides for a userId (not just current user)
    public List<Ride> getRidesByUserId(String userId) {
        return rideRepository.findByUserId(userId);
    }

    // 6) Rides for userId filtered by status
    public List<Ride> getRidesByUserAndStatus(String userId, String status) {
        return rideRepository.findByUserIdAndStatus(userId, status);
    }

    // 7) Driver's active rides (ACCEPTED)
    public List<Ride> getActiveRidesForDriver(String driverId) {
        return rideRepository.findByDriverIdAndStatus(driverId, "ACCEPTED");
    }

    // 8) Filter by status + keyword (pickup/drop)
    public List<Ride> filterByStatusAndKeyword(String status, String search) {
        List<Ride> base = rideRepository.findByStatus(status);
        if (search == null || search.isBlank()) {
            return base;
        }
        String text = search.toLowerCase();
        return base.stream()
                .filter(r ->
                        (r.getPickupLocation() != null && r.getPickupLocation().toLowerCase().contains(text)) ||
                                (r.getDropLocation() != null && r.getDropLocation().toLowerCase().contains(text))
                )
                .collect(Collectors.toList());
    }

    public List<Ride> advancedSearch(String search,
                                     String status,
                                     String sortBy,
                                     String order,
                                     int page,
                                     int size) {

        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "fare";
        }

        if (order == null || order.isBlank()) {
            order = "asc";
        }

        List<Ride> filtered;
        if (status != null && !status.isBlank()) {
            filtered = filterByStatusAndKeyword(status, search);
        } else if (search != null && !search.isBlank()) {
            filtered = search(search);
        } else {
            filtered = rideRepository.findAll();
        }

        final String sortField = sortBy;
        final String sortOrder = order;

        filtered.sort((a, b) -> {
            int cmp = 0;

            if ("fare".equalsIgnoreCase(sortField)) {
                double fa = a.getFare() != null ? a.getFare() : 0.0;
                double fb = b.getFare() != null ? b.getFare() : 0.0;
                cmp = Double.compare(fa, fb);
            } else if ("createdDate".equalsIgnoreCase(sortField)) {
                LocalDate d1 = a.getCreatedDate();
                LocalDate d2 = b.getCreatedDate();

                if (d1 != null && d2 != null) {
                    cmp = d1.compareTo(d2);
                } else if (d1 == null && d2 != null) {
                    cmp = -1;
                } else if (d1 != null && d2 == null) {
                    cmp = 1;
                } else {
                    cmp = 0;
                }
            }

            if ("desc".equalsIgnoreCase(sortOrder)) {
                cmp = -cmp;
            }

            return cmp;
        });

        int from = page * size;
        int to = Math.min(from + size, filtered.size());

        if (from >= filtered.size()) {
            return new ArrayList<>();
        }

        return filtered.subList(from, to);
    }


    // 14) Rides on a specific date
    public List<Ride> getRidesByDate(LocalDate date) {
        return rideRepository.findByCreatedDate(date);
    }



}
