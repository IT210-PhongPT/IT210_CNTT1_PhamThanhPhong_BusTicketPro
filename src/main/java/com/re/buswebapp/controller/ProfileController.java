package com.re.buswebapp.controller;

import com.re.buswebapp.dto.request.ProfileUpdateRequest;
import com.re.buswebapp.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        var profile = profileService.getProfile(userDetails.getUsername());
        model.addAttribute("profile", profile);

        ProfileUpdateRequest req = new ProfileUpdateRequest();
        if (profile != null) {
            req.setFullName(profile.getFullName());
            req.setPhone(profile.getPhone());
            req.setEmail(profile.getEmail());
            req.setAddress(profile.getAddress());
        }
        model.addAttribute("profileUpdateRequest", req);
        return "passenger/profile";
    }

    @PostMapping
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @Valid @ModelAttribute ProfileUpdateRequest request,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("profile", profileService.getProfile(userDetails.getUsername()));
            return "passenger/profile";
        }

        try {
            profileService.updateProfile(userDetails.getUsername(), request);
            redirectAttributes.addFlashAttribute("success", "Cập nhật hồ sơ thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}