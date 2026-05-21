package com.re.buswebapp.dto.response;

import com.re.buswebapp.entity.Trip;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TripResponse {
    private Long id;
    private String originName;
    private String destinationName;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal basePrice;
    private String busType;
    private String licensePlate;
    private long availableSeats;

    public static TripResponse from(Trip trip, long availableSeats) {
        TripResponse dto = new TripResponse();
        dto.id             = trip.getId();
        dto.originName     = trip.getRoute().getOrigin().getName();
        dto.destinationName= trip.getRoute().getDestination().getName();
        dto.departureTime  = trip.getDepartureTime();
        dto.arrivalTime    = trip.getArrivalTime();
        dto.basePrice      = trip.getBasePrice();
        dto.busType        = trip.getBus().getBusType();
        dto.licensePlate   = trip.getBus().getLicensePlate();
        dto.availableSeats = availableSeats;
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getOriginName() {
        return originName;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public String getBusType() {
        return busType;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public long getAvailableSeats() {
        return availableSeats;
    }
}