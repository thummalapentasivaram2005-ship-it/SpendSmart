
package com.spendsmart.controller;

import com.spendsmart.entity.User;
import com.spendsmart.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileController(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
}
    @GetMapping("/profile")
    public String showProfile(
            Authentication authentication,
            Model model) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        model.addAttribute("user", user);

        return "profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(
            Authentication authentication,
            Model model) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        model.addAttribute("user", user);

        return "edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String email,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        if (email == null || email.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Email cannot be empty.");
            return "redirect:/profile/edit";
        }

        email = email.trim();

        if (!email.equalsIgnoreCase(user.getEmail())
                && userRepository.existsByEmail(email)) {

            redirectAttributes.addFlashAttribute(
                    "error", "This email is already registered.");
            return "redirect:/profile/edit";
        }

        user.setEmail(email);
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success", "Profile updated successfully!");

        return "redirect:/profile";
    }

@GetMapping("/profile/change-password")
public String showChangePasswordPage() {
    return "change-password";
}

@PostMapping("/profile/change-password")
public String changePassword(
        @RequestParam String currentPassword,
        @RequestParam String newPassword,
        @RequestParam String confirmPassword,
        Authentication authentication,
        Model model) {

    User user = userRepository
            .findByUsername(authentication.getName())
            .orElseThrow();

    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
        model.addAttribute("error", "Current password is incorrect.");
        return "change-password";
    }

    if (newPassword == null || newPassword.length() < 8) {
        model.addAttribute("error",
                "New password must contain at least 8 characters.");
        return "change-password";
    }

    if (!newPassword.equals(confirmPassword)) {
        model.addAttribute("error", "New passwords do not match.");
        return "change-password";
    }

    if (passwordEncoder.matches(newPassword, user.getPassword())) {
        model.addAttribute("error",
                "New password must be different from your current password.");
        return "change-password";
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);

    return "redirect:/profile?passwordChanged";
}

}
    