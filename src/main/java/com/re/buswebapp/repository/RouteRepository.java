package com.re.buswebapp.repository;

import com.re.buswebapp.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findByOriginIdAndDestinationId(Long originId, Long destinationId);

    List<Route> findByOriginId(Long originId);

    @Query("SELECT r FROM Route r JOIN FETCH r.origin JOIN FETCH r.destination")
    List<Route> findAllWithLocations();
}
