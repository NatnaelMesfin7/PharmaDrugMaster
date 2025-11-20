package com.example.Pharma.Drug.Master.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.Pharma.Drug.Master.Entity.User;
import com.example.Pharma.Drug.Master.Service.UserService;

@Controller
@RequestMapping("/users")
public class LoginController {

    private final UserService userService;

    @Autowired
    public LoginController(UserService userService) {
        this.userService = userService;
    }

    // ✅ Show registration form
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "users/register"; // templates/register.html
    }

    // ✅ Handle registration form submission
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user,
                               @RequestParam(defaultValue = "PHARMACIST") String role,
                               Model model) {
        try {
            userService.registerUser(user, role);
            model.addAttribute("successMessage", "Registration successful!");
            return "users/login"; // redirect to login page
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "users/register";
        }
    }

    // ✅ Show login form
    @GetMapping("/login")
    public String showLoginPage() {
        return "users/login"; // templates/users/login.html
    }
}
