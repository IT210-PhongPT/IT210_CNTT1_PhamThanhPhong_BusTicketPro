package com.re.buswebapp.controller;

import com.re.buswebapp.service.StaffService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff")
public class StaffController {
    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/tickets")
    public String pendingTickets(Model model) {
        model.addAttribute("tickets", staffService.getPendingTickets());
        return "staff/ticket-queue";
    }

    @PostMapping("/tickets/{id}/confirm")
    public String confirm(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            staffService.confirmTicket(id);
            redirectAttributes.addFlashAttribute("success", "Xác nhận thanh toán thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/tickets";
    }

    @PostMapping("/tickets/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         @RequestParam(required = false) String reason,
                         RedirectAttributes redirectAttributes) {
        try {
            staffService.cancelTicket(id, reason);
            redirectAttributes.addFlashAttribute("success", "Đã hủy vé và giải phóng ghế");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/tickets";
    }
}