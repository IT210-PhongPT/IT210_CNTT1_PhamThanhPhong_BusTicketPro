package com.re.buswebapp.service;

import com.re.buswebapp.dto.request.TripSearchRequest;
import com.re.buswebapp.dto.response.SeatResponse;
import com.re.buswebapp.dto.response.TripResponse;
import com.re.buswebapp.entity.Location;
import com.re.buswebapp.entity.Trip;
import com.re.buswebapp.repository.LocationRepository;
import com.re.buswebapp.repository.SeatRepository;
import com.re.buswebapp.repository.TripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final LocationRepository locationRepository;

    public TripService(TripRepository tripRepository,
                       SeatRepository seatRepository,
                       LocationRepository locationRepository) {
        this.tripRepository = tripRepository;
        this.seatRepository = seatRepository;
        this.locationRepository = locationRepository;
    }

    public List<TripResponse> searchTrips(TripSearchRequest request) {
        LocalDateTime startOfDay = request.getDepartureDate().atStartOfDay();
        LocalDateTime endOfDay   = request.getDepartureDate().atTime(23, 59, 59);

        List<Trip> trips = tripRepository.findAvailableTrips(
                request.getOriginId(),
                request.getDestinationId(),
                startOfDay,
                endOfDay
        );

        return trips.stream()
                .map(trip -> TripResponse.from(trip,
                        seatRepository.countAvailableByTripId(trip.getId())))
                .collect(Collectors.toList());
    }

    @Transactional
    public void releaseExpiredSeats() {
        seatRepository.releaseExpiredSeats(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatMap(Long tripId) {
        return seatRepository.findByTripIdOrderBySeatNumberAsc(tripId)
                .stream()
                .map(SeatResponse::from)
                .collect(Collectors.toList());
    }

    public Trip findById(Long id) {
        return tripRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chuyến xe"));
    }

    public List<Location> findAllLocations() {
        return locationRepository.findAll();
    }
}