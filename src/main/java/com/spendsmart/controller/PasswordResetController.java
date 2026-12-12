
package com.spendsmart.controller;

import com.spendsmart.service.UserService;
import com.spendsmart.service.EmailService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PasswordResetController {

    private final UserService userService;
    private final EmailService emailService;

    public PasswordResetController(UserService userService,
                                   EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam String email,
            Model model) {

        try {
            String token =
                    userService.createPasswordResetToken(email.trim());

            emailService.sendPasswordResetEmail(email.trim(), token);

        } catch (IllegalArgumentException e) {
            // Keep the response generic for security.
       } catch (org.springframework.mail.MailException e) {
    System.err.println("EMAIL ERROR DETAILS:");
    e.printStackTrace();
}

        model.addAttribute(
                "message",
                "If the account exists, password reset instructions will be sent.");

        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(
            @RequestParam String token,
            Model model) {

        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(
            @RequestParam String token,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Model model) {

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("token", token);
            return "reset-password";
        }

        try {
            userService.resetPassword(token, newPassword);
            return "redirect:/login?resetSuccess";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("token", token);
            return "reset-password";
        }
    }
}
