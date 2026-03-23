package com.springboot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.VideoEntity;
import com.springboot.mapper.VideoMapper;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpHeaders;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final VideoService videoService;
    private final VideoMapper videoMapper;
    private static final String COOKIE_NAME = "watch_history";
    private static final int MAX_ITEMS = 50;
    private static final int COOKIE_AGE = 30 * 24 * 60 * 60; // 30 days

    public void addToHistory(Integer videoId, Integer userId, HttpServletRequest request,
            HttpServletResponse response) {
        String cookieName = (userId != null) ? COOKIE_NAME + "_" + userId : COOKIE_NAME + "_guest";
        String currentValue = getCookieValue(request, cookieName);
        List<HistoryItem> items = decode(currentValue);

        items.removeIf(item -> item.getVideoId().equals(videoId));
        items.add(0, new HistoryItem(videoId, LocalDateTime.now()));

        if (items.size() > MAX_ITEMS)
            items = items.subList(0, MAX_ITEMS);

        saveCookie(response, cookieName, encode(items));
    }

    public List<VideoSummaryDTO> getHistoryFromCookies(String cookieValue) {
        if (cookieValue == null || cookieValue.isEmpty()) {
            return new ArrayList<>();
        }
        List<HistoryItem> items = decode(cookieValue);
        List<VideoEntity> videos = new ArrayList<>();

        for (HistoryItem item : items) {
            try {
                VideoEntity video = videoService.getVideoEntityById(item.getVideoId());
                if (video != null) {
                    video.setWatchedAt(item.getWatchedAt());
                    videos.add(video);
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Video ID " + item.getVideoId() + " found in cookie but not in Database!");
            }
        }
        return videoMapper.toSummaryDTOs(videos);
    }

    public void removeFromHistory(Integer videoId, Integer userId, HttpServletRequest request,
            HttpServletResponse response) {
        String cookieName = (userId != null) ? COOKIE_NAME + "_" + userId : COOKIE_NAME + "_guest";
        List<HistoryItem> items = decode(getCookieValue(request, cookieName));
        items.removeIf(item -> item.getVideoId().equals(videoId));
        saveCookie(response, cookieName, encode(items));
    }

    public void clearHistory(Integer userId, HttpServletResponse response) {
        String cookieName = (userId != null) ? COOKIE_NAME + "_" + userId : COOKIE_NAME + "_guest";
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .path("/")
                .maxAge(0)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (name.equals(c.getName())) {
                    System.out.println(">>> Found History Cookie: " + name + " = " + c.getValue());
                    return c.getValue();
                }
            }
        }
        System.out.println(">>> History Cookie " + name + " NOT found in request");
        return "";
    }

    // --- Private Helper Methods ---

    private void saveCookie(HttpServletResponse response, String name, String value) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .path("/")
                .maxAge(COOKIE_AGE)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        System.out.println(">>> ResponseCookie Saved/Sent: " + name + " (SameSite=Lax)");
    }

    private String encode(List<HistoryItem> items) {
        try {
            String raw = items.stream()
                    .map(i -> i.getVideoId() + ":" + i.getWatchedAt().toString())
                    .collect(Collectors.joining("|"));
            return URLEncoder.encode(raw, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    private List<HistoryItem> decode(String value) {
        List<HistoryItem> list = new ArrayList<>();
        if (value == null || value.isEmpty())
            return list;
        try {
            String decodedValue = URLDecoder.decode(value, "UTF-8");
            String[] entries = decodedValue.split("\\|");
            for (String entry : entries) {
                String[] parts = entry.split(":", 2);
                if (parts.length >= 2) {
                    Integer videoId = Integer.parseInt(parts[0]);
                    LocalDateTime watchedAt = LocalDateTime.parse(parts[1]);
                    list.add(new HistoryItem(videoId, watchedAt));
                }
            }
        } catch (Exception e) {
            System.err.println("Decode failed: " + e.getMessage());
        }
        return list;
    }

    @lombok.AllArgsConstructor
    @lombok.Getter
    private static class HistoryItem {
        private Integer videoId;
        private LocalDateTime watchedAt;
    }
}