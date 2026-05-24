package com.example.SpringSecurity.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecurityController {

    @GetMapping("/public")
    public String publicPage() {
        return "This is public page";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "This is admin page";
    }
}
