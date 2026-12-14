package com.municipal.redressal.controller;

import com.municipal.redressal.config.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public AuthRestController(AuthenticationManager authManager, JwtUtil jwtUtil) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(body.get("email"), body.get("password"))
        );
        String role = auth.getAuthorities().iterator().next().getAuthority();
        String token = jwtUtil.generateToken(auth.getName(), role);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "email", auth.getName(),
                "role", role
        ));
    }
}