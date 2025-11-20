package com.example.Pharma.Drug.Master.Controller;

import com.example.Pharma.Drug.Master.Entity.User;
import com.example.Pharma.Drug.Master.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    // ✅ List Users
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/user-list";
    }

    // ✅ Show Add Form
    @GetMapping("/add_user")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-form";
    }

    // ✅ Create User
    @PostMapping("/add_user")
    public String addUser(@ModelAttribute("user") User user,
                          @RequestParam(defaultValue = "PHARMACIST") String role,
                          RedirectAttributes redirectAttributes) {

        try {
            userService.registerUser(user, role);
            redirectAttributes.addFlashAttribute("successMessage", "User added successfully!");
            return "redirect:/users";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/add_user";
        }
    }

    // ✅ Show Edit Form
    @GetMapping("/edit_user/{id}")
    public String editUser(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.getUserById(id);
            model.addAttribute("user", user);
            return "admin/user-form";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/users";
        }
    }

    // ✅ Update User
    @PostMapping("/update_user/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute("user") User user,
                             @RequestParam("role") String role,
                             RedirectAttributes redirectAttributes) {

        userService.updateUser(id, user, role);
        redirectAttributes.addFlashAttribute("successMessage", "User updated successfully!");

        return "redirect:/users";
    }


    // ✅ Delete User
    @GetMapping("/delete_user/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/users";
    }
}
