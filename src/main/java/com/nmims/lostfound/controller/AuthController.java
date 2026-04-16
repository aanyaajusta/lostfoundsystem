package com.nmims.lostfound.controller;

import com.nmims.lostfound.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // ✅ LOGIN PAGE
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ✅ SIGNUP PAGE
    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    // ✅ HANDLE SIGNUP
    @PostMapping("/signup")
    public String signup(@RequestParam String name,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String role,
                         @RequestParam(required = false) String phone,
                         Model model) {

        try {
            userService.registerUser(name, email, password, role.toUpperCase(), phone);

            // ✅ redirect to login with success message
            return "redirect:/login?registered";

        } catch (Exception e) {

            // ✅ show error on signup page
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
    }
}