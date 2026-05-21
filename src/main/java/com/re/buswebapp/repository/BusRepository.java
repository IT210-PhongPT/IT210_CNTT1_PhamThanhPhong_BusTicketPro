package com.re.buswebapp.repository;

import com.re.buswebapp.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {
    boolean existsByLicensePlate(String licensePlate);

    Optional<Bus> findByLicensePlate(String licensePlate);

    List<Bus> findByIsActiveTrue();
}