package com.re.buswebapp.controller;

import com.re.buswebapp.dto.request.TripSearchRequest;
import com.re.buswebapp.service.TripService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping("/search")
    public String searchForm(Model model) {
        model.addAttribute("tripSearchRequest", new TripSearchRequest());
        model.addAttribute("locations", tripService.findAllLocations());
        return "passenger/search";
    }

    @GetMapping("/results")
    public String searchResults(@Valid @ModelAttribute("tripSearchRequest") TripSearchRequest request,
                                BindingResult bindingResult,
                                Model model) {
        model.addAttribute("locations", tripService.findAllLocations());
        if (bindingResult.hasErrors()) {
            return "passenger/search";
        }
        model.addAttribute("trips", tripService.searchTrips(request));
        return "passenger/search";
    }

    @GetMapping("/{tripId}/seats")
    public String seatMap(@PathVariable Long tripId, Model model) {
        tripService.releaseExpiredSeats();

        model.addAttribute("trip", tripService.findById(tripId));
        model.addAttribute("seats", tripService.getSeatMap(tripId));
        return "passenger/seat-map";
    }
}