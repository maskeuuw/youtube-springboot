package com.springboot.controller;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.HashMap;
import java.util.Map;

import com.springboot.dto.ChannelDTO;
import com.springboot.dto.UserDTO;
import com.springboot.service.SubscribeService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscribeController {

    private final SubscribeService subscribeService;

    @PostMapping("/action")
    public ResponseEntity<Map<String, Object>> handleSubscription(
            @RequestBody Map<String, Object> payload,
            HttpSession session) {

        Integer channelId = payload.get("channelId") != null ? ((Number) payload.get("channelId")).intValue() : null;
        String action = (String) payload.get("action");

        if (channelId == null || action == null) {
            return ResponseEntity.badRequest().body(errorResponse("channelId and action are required"));
        }

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("Please login to subscribe"));
        }

        try {
            if ("subscribe".equals(action)) {
                subscribeService.subscribeToChannel(channelId, currentUser.getUserId());
            } else if ("unsubscribe".equals(action)) {
                subscribeService.unsubscribeFromChannel(channelId, currentUser.getUserId());
            } else {
                return ResponseEntity.badRequest().body(errorResponse("Invalid action"));
            }
            return ResponseEntity.ok(successResponse("Success"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("An error occurred"));
        }
    }

    @PostMapping("/{channelId}/toggle")
    public ResponseEntity<Map<String, Object>> toggleSubscription(
            @PathVariable("channelId") Integer channelId,
            HttpSession session) {

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("Please login to subscribe"));
        }

        try {
            boolean isSubscribed = subscribeService.isSubscribed(channelId, currentUser.getUserId());
            if (isSubscribed) {
                subscribeService.unsubscribeFromChannel(channelId, currentUser.getUserId());
                return ResponseEntity.ok(successResponse("Unsubscribed successfully"));
            } else {
                subscribeService.subscribeToChannel(channelId, currentUser.getUserId());
                return ResponseEntity.ok(successResponse("Subscribed successfully!"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("An error occurred"));
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSubscriptions(HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("Please login to view subscriptions"));
        }

        try {
            List<ChannelDTO> subscribedChannels = subscribeService
                    .getEnrichedSubscribedChannels(currentUser.getUserId());
            Map<String, Object> response = successResponse("Subscriptions loaded");
            response.put("subscribedChannels", subscribedChannels);
            response.put("subscriptionCount", subscribedChannels.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Failed to load subscriptions"));
        }
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<Map<String, Object>> unsubscribeFromChannel(
            @RequestBody Map<String, Integer> payload,
            HttpSession session) {

        Integer channelId = payload.get("channelId");
        if (channelId == null) {
            return ResponseEntity.badRequest().body(errorResponse("channelId is required"));
        }

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("Please login to unsubscribe"));
        }

        try {
            boolean success = subscribeService.unsubscribeFromChannel(channelId, currentUser.getUserId());
            if (success) {
                return ResponseEntity.ok(successResponse("Unsubscribed successfully"));
            } else {
                return ResponseEntity.status(500).body(errorResponse("Failed to unsubscribe"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("An error occurred"));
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