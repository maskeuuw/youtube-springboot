package com.springboot.controller;
 
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.dto.UserDTO;
import com.springboot.service.LikedVideoService;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/liked-videos")
@RequiredArgsConstructor
public class LikedVideoController {

    private final LikedVideoService likedVideoService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getLikedVideos(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        List<VideoSummaryDTO> likedVideos = likedVideoService.getLikedVideos(currentUser.getUserId());
        long count = likedVideoService.getLikedCount(currentUser.getUserId());
        Map<String, Object> response = new HashMap<>();
        response.put("videos", likedVideos);
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<Map<String, Object>> removeLikedVideo(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        boolean success = likedVideoService.removeLikedVideo(videoId, currentUser.getUserId());
        return success ? ResponseEntity.ok(successResponse("Video removed")) : ResponseEntity.badRequest().body(errorResponse("Failed to remove"));
    }

    @DeleteMapping("/clear-all")
    public ResponseEntity<Map<String, Object>> clearAllLikedVideos(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        boolean success = likedVideoService.clearAllLikedVideos(currentUser.getUserId());
        return success ? ResponseEntity.ok(successResponse("All cleared")) : ResponseEntity.badRequest().body(errorResponse("Failed to clear"));
    }

    @PostMapping("/{videoId}/like")
    public ResponseEntity<Map<String, Object>> likeVideo(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        boolean success = likedVideoService.likeVideo(videoId, currentUser.getUserId());
        return success ? ResponseEntity.ok(successResponse("Video liked")) : ResponseEntity.badRequest().body(errorResponse("Failed to like"));
    }

    @PostMapping("/{videoId}/unlike")
    public ResponseEntity<Map<String, Object>> unlikeVideo(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        boolean success = likedVideoService.unlikeVideo(videoId, currentUser.getUserId());
        return success ? ResponseEntity.ok(successResponse("Video unliked")) : ResponseEntity.badRequest().body(errorResponse("Failed to unlike"));
    }

    @GetMapping("/{videoId}/check")
    public ResponseEntity<Map<String, Object>> checkLiked(@PathVariable Integer videoId, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        boolean isLiked = currentUser != null && likedVideoService.isVideoLiked(videoId, currentUser.getUserId());
        Map<String, Object> response = new HashMap<>();
        response.put("liked", isLiked);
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