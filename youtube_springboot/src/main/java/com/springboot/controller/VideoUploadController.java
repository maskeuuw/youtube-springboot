package com.springboot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.springboot.dto.UserDTO;
import com.springboot.service.ChannelService;
import com.springboot.service.VideoService;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoUploadController {

    private final VideoService videoService;
    private final ChannelService channelService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadVideo(
            @RequestParam("videoFile") MultipartFile videoFile,
            @RequestParam("videoName") String videoName,
            @RequestParam(value = "videoDesc", required = false) String videoDesc,
            @RequestParam(value = "thumbnail", required = false) MultipartFile thumbnail,
            @RequestParam("videoVisibility") String visibility,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            HttpSession session) {

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }

        try {
            // Validate and upload
            Integer channelId = channelService.getChannelByUserId(currentUser.getUserId()).getChannelId();
            videoService.uploadVideo(channelId, videoName, videoDesc, visibility, categoryId, videoFile, thumbnail);
            return ResponseEntity.ok(successResponse("Video uploaded successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorResponse("Upload failed: " + e.getMessage()));
        }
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