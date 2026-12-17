package com.productpage.studio.controller;

import com.productpage.studio.model.User;
import com.productpage.studio.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    public record LoginRequest(String email, String password) {}

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        var res = authService.login(req.email(), req.password());
        User u = res.user();
        return Map.of("token", res.token(), "user", Map.of("id", u.getId(), "email", u.getEmail(), "name", u.getName()));
    }

    @GetMapping("/me")
    public Map<String, Object> me(org.springframework.security.core.Authentication auth) {
        User u = (User) auth.getPrincipal();
        return Map.of("id", u.getId(), "email", u.getEmail(), "name", u.getName());
    }
}
