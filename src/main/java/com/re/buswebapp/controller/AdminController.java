package com.re.buswebapp.controller;

import com.re.buswebapp.dto.request.BusRequest;
import com.re.buswebapp.service.BusService;
import jakarta.validation.Valid;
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
@RequestMapping("/admin")
public class AdminController {
    private final BusService busService;

    public AdminController(BusService busService) {
        this.busService = busService;
    }

    @GetMapping("/buses")
    public String listBuses(Model model) {
        model.addAttribute("buses", busService.findAll());
        model.addAttribute("busRequest", new BusRequest());
        return "admin/bus-management";
    }

    @GetMapping("/buses/new")
    public String newBusForm(Model model) {
        model.addAttribute("busRequest", new BusRequest());
        return "admin/bus-form";
    }

    @PostMapping("/buses")
    public String createBus(@Valid @ModelAttribute BusRequest request,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (bindingResult.hasErrors()) {
            return "admin/bus-form";
        }
        try {
            busService.create(request);
            redirectAttributes.addFlashAttribute("success", "Thêm xe thành công");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/bus-form";
        }
        return "redirect:/admin/buses";
    }

    @GetMapping("/buses/{id}/edit")
    public String editBusForm(@PathVariable Long id, Model model) {
        var bus = busService.findById(id);
        BusRequest request = new BusRequest();
        request.setLicensePlate(bus.getLicensePlate());
        request.setBusType(bus.getBusType());
        request.setTotalSeats(bus.getTotalSeats());
        request.setBrand(bus.getBrand());
        request.setDriverName(bus.getDriverName());
        request.setDriverPhone(bus.getDriverPhone());
        model.addAttribute("busRequest", request);
        model.addAttribute("busId", id);
        return "admin/bus-form";
    }

    @PostMapping("/buses/{id}")
    public String updateBus(@PathVariable Long id,
                            @Valid @ModelAttribute BusRequest request,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("busId", id);
            return "admin/bus-form";
        }
        try {
            busService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Cập nhật xe thành công");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("busId", id);
            return "admin/bus-form";
        }
        return "redirect:/admin/buses";
    }

    @PostMapping("/buses/{id}/delete")
    public String deleteBus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            busService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Đã xóa xe thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/buses";
    }
}