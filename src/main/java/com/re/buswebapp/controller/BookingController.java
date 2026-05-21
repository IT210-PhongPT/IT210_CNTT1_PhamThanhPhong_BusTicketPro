package com.re.buswebapp.controller;

import com.re.buswebapp.dto.request.BookingRequest;
import com.re.buswebapp.dto.request.TicketLookupRequest;
import com.re.buswebapp.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/booking")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/confirm")
    public String confirmForm(@ModelAttribute BookingRequest request, Model model) {
        model.addAttribute("bookingRequest", request);
        return "passenger/booking-confirm";
    }

    @PostMapping
    public String book(@Valid @ModelAttribute BookingRequest request,
                       BindingResult bindingResult,
                       @AuthenticationPrincipal UserDetails userDetails,
                       RedirectAttributes redirectAttributes,
                       Model model) {
        if (bindingResult.hasErrors()) {
            return "passenger/booking-confirm";
        }

        try {
            String username = userDetails != null ? userDetails.getUsername() : null;
            var ticket = bookingService.book(request, username);
            redirectAttributes.addFlashAttribute("ticket", ticket);
            redirectAttributes.addFlashAttribute("success", "Đặt vé thành công! Mã vé: " + ticket.getTicketCode());
            return "redirect:/booking/success";
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "passenger/booking-confirm";
        }
    }

    @GetMapping("/success")
    public String bookingSuccess() {
        return "passenger/booking-success";
    }

    @GetMapping("/lookup")
    public String lookupForm(Model model) {
        model.addAttribute("ticketLookupRequest", new TicketLookupRequest());
        return "passenger/ticket-lookup";
    }

    @PostMapping("/lookup")
    public String lookup(@Valid @ModelAttribute TicketLookupRequest request,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            return "passenger/ticket-lookup";
        }

        try {
            model.addAttribute("ticket", bookingService.lookup(request.getTicketCode(), request.getPhone()));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "passenger/ticket-lookup";
    }

    @PostMapping("/{ticketCode}/cancel")
    public String cancel(@PathVariable String ticketCode,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelByPassenger(ticketCode, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("success", "Hủy vé thành công");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/passenger/tickets";
    }

    @GetMapping("/my-tickets")
    public String myTickets(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("tickets", bookingService.getMyTickets(userDetails.getUsername()));
        return "passenger/my-tickets";
    }
}