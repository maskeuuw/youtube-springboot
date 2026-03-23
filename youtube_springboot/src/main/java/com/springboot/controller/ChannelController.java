package com.springboot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.springboot.dto.ChannelDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.dto.UserDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.service.ChannelService;
import com.springboot.service.VideoService;

import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;
    private final VideoService videoService;

    @GetMapping("/{channelId}")
    public ResponseEntity<ChannelDTO> getChannel(@PathVariable Integer channelId,
            @RequestParam(required = false) Integer userId) {
        ChannelDTO channel = channelService.getChannelById(channelId);
        return ResponseEntity.ok(channel);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createChannel(@RequestParam String channelName,
            @RequestParam(required = false) String channelDesc,
            @RequestParam(value = "channelImage", required = false) MultipartFile imageFile,
            HttpSession session) throws IOException {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }

        ChannelEntity tempChannel = new ChannelEntity();
        tempChannel.setChannelName(channelName);
        tempChannel.setChannelDesc(channelDesc);

        ChannelDTO created;
        if (imageFile != null && !imageFile.isEmpty()) {
            created = channelService.createChannelWithImage(tempChannel, currentUser.getUserId(), imageFile);
        } else {
            created = channelService.createChannel(tempChannel, currentUser.getUserId());
        }
        return ResponseEntity.ok(successResponseWithData("Channel created", "channel", created));
    }

    @PutMapping("/{channelId}")
    public ResponseEntity<Map<String, Object>> updateChannel(@PathVariable Integer channelId,
            @RequestParam(required = false) String channelName,
            @RequestParam(required = false) String channelDesc,
            @RequestParam(value = "channelImage", required = false) MultipartFile imageFile,
            HttpSession session) throws IOException {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }

        ChannelEntity tempChannel = new ChannelEntity();
        tempChannel.setChannelId(channelId);
        tempChannel.setChannelName(channelName);
        tempChannel.setChannelDesc(channelDesc);

        ChannelDTO updated;
        if (imageFile != null && !imageFile.isEmpty()) {
            updated = channelService.updateChannelWithImage(tempChannel, imageFile);
        } else {
            updated = channelService.updateChannel(tempChannel);
        }
        return ResponseEntity.ok(successResponseWithData("Channel updated", "channel", updated));
    }

    @DeleteMapping("/{channelId}")
    public ResponseEntity<Map<String, Object>> deleteChannel(@PathVariable Integer channelId,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }

        channelService.deleteChannel(channelId);
        return ResponseEntity.ok(successResponse("Channel deleted"));
    }

    @GetMapping("/{channelId}/videos")
    public ResponseEntity<List<VideoSummaryDTO>> getChannelVideos(@PathVariable Integer channelId,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(required = false) Integer userId) {
        List<VideoSummaryDTO> videos = videoService.getPublicVideosByChannelId(channelId);
        // Apply sorting if needed (service should handle)
        return ResponseEntity.ok(videos);
    }

    @PostMapping("/{channelId}/subscribe")
    public ResponseEntity<Map<String, Object>> subscribe(@PathVariable Integer channelId,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        channelService.subscribeToChannel(currentUser.getUserId(), channelId);
        return ResponseEntity.ok(successResponse("Subscribed"));
    }

    @PostMapping("/{channelId}/unsubscribe")
    public ResponseEntity<Map<String, Object>> unsubscribe(@PathVariable Integer channelId,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        channelService.unsubscribeFromChannel(currentUser.getUserId(), channelId);
        return ResponseEntity.ok(successResponse("Unsubscribed"));
    }

    private Map<String, Object> successResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        return response;
    }

    private Map<String, Object> successResponseWithData(String message, String key, Object data) {
        Map<String, Object> response = successResponse(message);
        response.put(key, data);
        return response;
    }

    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}