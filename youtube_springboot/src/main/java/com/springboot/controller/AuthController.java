package com.springboot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.UserDTO;
import com.springboot.service.AuthService;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> payload,
            HttpSession session) {
        String email = payload.get("email");
        String password = payload.get("password");
        try {
            UserDTO user = authService.authenticate(email, password);
            session.setAttribute("currentUser", user);
            session.setAttribute("userId", user.getUserId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", user);
            response.put("message", "Login successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(errorResponse(e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> payload,
            HttpSession session) {
        String userName = payload.get("userName");
        String email = payload.get("email");
        String password = payload.get("password");
        String confirmPassword = payload.get("confirmPassword");
        if (!password.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body(errorResponse("Passwords do not match"));
        }

        try {
            UserDTO registered = authService.register(userName, email, password);
            session.setAttribute("currentUser", registered);
            session.setAttribute("userId", registered.getUserId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", registered);
            response.put("message", "Registration successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Logged out"));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("Not logged in"));
        }
        return ResponseEntity.ok(Map.of("success", true, "user", currentUser));
    }

    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}