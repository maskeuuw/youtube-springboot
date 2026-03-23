package com.springboot.controller;

 
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.UserDTO;
import com.springboot.service.ReactService;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class ReactController {

    private final ReactService reactService;

    @PostMapping("/{videoId}/like")
    public ResponseEntity<Map<String, Object>> likeVideo(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        reactService.likeVideo(videoId, currentUser.getUserId());
        return ResponseEntity.ok(successResponse("Liked"));
    }

    @PostMapping("/{videoId}/dislike")
    public ResponseEntity<Map<String, Object>> dislikeVideo(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        reactService.dislikeVideo(videoId, currentUser.getUserId());
        return ResponseEntity.ok(successResponse("Disliked"));
    }

    @DeleteMapping("/{videoId}/reaction")
    public ResponseEntity<Map<String, Object>> removeReaction(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        reactService.removeReaction(videoId, currentUser.getUserId());
        return ResponseEntity.ok(successResponse("Reaction removed"));
    }

    private Map<String, Object> successResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        return response;
    }

    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}