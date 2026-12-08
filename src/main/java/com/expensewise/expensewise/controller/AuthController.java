
package com.expensewise.expensewise.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.expensewise.expensewise.entity.User;
import com.expensewise.expensewise.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        name = name.trim();
        email = email.trim();

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "All fields are required.");
            return "redirect:/register";
        }

        if (name.length() > 100) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Name cannot exceed 100 characters.");
            return "redirect:/register";
        }

        if (email.length() > 254
                || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter a valid email address.");
            return "redirect:/register";
        }

        if (password.length() < 8) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Password must contain at least 8 characters.");
            return "redirect:/register";
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Password is too long. Please use at most 72 UTF-8 bytes.");
            return "redirect:/register";
        }

        try {
            User user = new User();

            user.setName(name);
            user.setEmail(email);
            user.setPassword(password);

            userService.registerUser(user);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful! Please log in.");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());

            return "redirect:/register";
        }
    }
}
