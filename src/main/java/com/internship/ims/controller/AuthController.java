package com.internship.ims.controller;

import com.internship.ims.dto.RegistrationDto;
import com.internship.ims.entity.User;
import com.internship.ims.exception.UserAlreadyExistsException;
import com.internship.ims.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid email or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registrationDto", new RegistrationDto());
        model.addAttribute("roles", new User.Role[]{User.Role.STUDENT, User.Role.EMPLOYER});
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationDto") RegistrationDto dto,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("roles", new User.Role[]{User.Role.STUDENT, User.Role.EMPLOYER});
            return "auth/register";
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("roles", new User.Role[]{User.Role.STUDENT, User.Role.EMPLOYER});
            return "auth/register";
        }

        try {
            userService.registerUser(dto);
            redirectAttributes.addFlashAttribute("success",
                    "Account created successfully! Please login to continue.");
            return "redirect:/auth/login";
        } catch (UserAlreadyExistsException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", new User.Role[]{User.Role.STUDENT, User.Role.EMPLOYER});
            return "auth/register";
        }
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/auth/login";
    }
}
