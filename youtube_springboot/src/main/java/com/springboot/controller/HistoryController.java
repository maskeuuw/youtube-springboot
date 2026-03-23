package com.springboot.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.dto.UserDTO;
import com.springboot.service.HistoryService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    public ResponseEntity<List<VideoSummaryDTO>> getHistory(HttpServletRequest request, HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        String cookieName = (currentUser != null) ? "watch_history_" + currentUser.getUserId() : "watch_history_guest";
        String cookieValue = historyService.getCookieValue(request, cookieName);
        List<VideoSummaryDTO> history = historyService.getHistoryFromCookies(cookieValue);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToHistory(@RequestBody Map<String, Integer> payload,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {
        Integer videoId = payload.get("videoId");
        if (videoId == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "videoId is required"));
        }
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        Integer userId = (currentUser != null) ? currentUser.getUserId() : null;
        historyService.addToHistory(videoId, userId, request, response);
        return ResponseEntity.ok(Map.of("success", true, "message", "Added to history"));
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<Map<String, Object>> removeFromHistory(@PathVariable Integer videoId,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        Integer userId = (currentUser != null) ? currentUser.getUserId() : null;
        historyService.removeFromHistory(videoId, userId, request, response);
        return ResponseEntity.ok(Map.of("success", true, "message", "Removed from history"));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearHistory(HttpServletResponse response,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        Integer userId = (currentUser != null) ? currentUser.getUserId() : null;
        historyService.clearHistory(userId, response);
        return ResponseEntity.ok(Map.of("success", true, "message", "History cleared"));
    }
}