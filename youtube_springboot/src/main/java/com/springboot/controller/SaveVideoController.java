package com.springboot.controller;
 
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.dto.UserDTO;
import com.springboot.service.SaveVideoService;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/watch-later")
@RequiredArgsConstructor
public class SaveVideoController {

    private final SaveVideoService saveVideoService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSavedVideos(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        List<VideoSummaryDTO> videos = saveVideoService.getSavedVideos(currentUser.getUserId());
        int count = saveVideoService.getSavedVideoCount(currentUser.getUserId());
        Map<String, Object> response = new HashMap<>();
        response.put("videos", videos);
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{videoId}")
    public ResponseEntity<Map<String, Object>> toggleSave(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        boolean success = saveVideoService.toggleSaveVideo(currentUser.getUserId(), videoId);
        boolean isSaved = saveVideoService.isVideoSaved(currentUser.getUserId(), videoId);
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("saved", isSaved);
        response.put("message", isSaved ? "Video saved" : "Video removed");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<Map<String, Object>> removeSaved(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        boolean success = saveVideoService.removeSavedVideo(currentUser.getUserId(), videoId);
        return success ? ResponseEntity.ok(successResponse("Removed")) : ResponseEntity.badRequest().body(errorResponse("Failed to remove"));
    }

    @DeleteMapping("/clear-all")
    public ResponseEntity<Map<String, Object>> clearAll(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        saveVideoService.clearAllSavedVideos(currentUser.getUserId());
        return ResponseEntity.ok(successResponse("All cleared"));
    }

    @GetMapping("/{videoId}/check")
    public ResponseEntity<Map<String, Object>> checkSaved(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        boolean isSaved = currentUser != null && saveVideoService.isVideoSaved(currentUser.getUserId(), videoId);
        Map<String, Object> response = new HashMap<>();
        response.put("saved", isSaved);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getCount(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        int count = saveVideoService.getSavedVideoCount(currentUser.getUserId());
        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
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