package com.example.inventory;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    UserService userService = new UserService();

   
    @GetMapping("/")
    public String loginPage() {
        return "login";
    }

   //login
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password) {

        try {
            if (userService.login(username, password)) {
                return "redirect:/dashboard";
            } else {
                return "login"; 
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "login";
        }
    }

    // SIGNUP LOGIC
    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password) {

        try {
            userService.register(username, password);
            return "login"; 
        } catch (Exception e) {
            e.printStackTrace();
            return "login";
        }
    }
}