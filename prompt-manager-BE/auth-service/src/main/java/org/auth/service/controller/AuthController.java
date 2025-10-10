package org.auth.service.controller;

import org.auth.service.dto.AuthResponse;
import org.auth.service.dto.LoginRequest;
import org.auth.service.dto.RegisterRequest;
import org.auth.service.entity.User;
import org.auth.service.repository.UserRepository;
import org.auth.service.service.AuthService;
import org.auth.service.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;
    private JwtUtil jwtUtil;
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public Map<String, String> logout() {
        // In stateless JWT systems, logout is handled client-side
        Map<String, String> res = new HashMap<>();
        res.put("message", "Logout successful (token invalidated client-side)");
        return res;
    }

    @GetMapping("/profile")
    public Map<String, Object> profile(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer "))
            throw new RuntimeException("Missing token");

        String token = header.substring(7);
        if (!jwtUtil.validateToken(token))
            throw new RuntimeException("Invalid token");

        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> res = new HashMap<>();
        res.put("email", user.getEmail());
        return res;
    }
}
