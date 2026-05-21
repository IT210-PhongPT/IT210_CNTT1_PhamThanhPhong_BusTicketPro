package com.re.buswebapp.service;

import com.re.buswebapp.dto.request.BusRequest;
import com.re.buswebapp.entity.Bus;
import com.re.buswebapp.repository.BusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BusService {
    private final BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public List<Bus> findAll() {
        return busRepository.findByIsActiveTrue();
    }

    public Bus findById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy xe với id: " + id));
    }

    @Transactional
    public Bus create(BusRequest request) {
        if (busRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new IllegalArgumentException("Biển số xe đã tồn tại");
        }
        Bus bus = new Bus();
        mapRequestToBus(request, bus);
        return busRepository.save(bus);
    }

    @Transactional
    public Bus update(Long id, BusRequest request) {
        Bus bus = findById(id);
        if (!bus.getLicensePlate().equals(request.getLicensePlate())
                && busRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new IllegalArgumentException("Biển số xe đã tồn tại");
        }
        mapRequestToBus(request, bus);
        return busRepository.save(bus);
    }

    @Transactional
    public void delete(Long id) {
        Bus bus = findById(id);
        bus.setActive(false);
        busRepository.save(bus);
    }

    private void mapRequestToBus(BusRequest request, Bus bus) {
        bus.setLicensePlate(request.getLicensePlate());
        bus.setBusType(request.getBusType());
        bus.setTotalSeats(request.getTotalSeats());
        bus.setBrand(request.getBrand());
        bus.setDriverName(request.getDriverName());
        bus.setDriverPhone(request.getDriverPhone());
    }
}