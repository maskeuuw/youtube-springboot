package com.springboot.controller;

import com.springboot.dto.PlaylistDTO;
import com.springboot.dto.UserDTO;
import com.springboot.service.PlaylistService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    // Create Playlist
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPlaylist(
            @RequestParam String name,
            @RequestParam(required = false) String desc,
            @RequestParam(required = false, defaultValue = "public") String visibility,
            HttpSession session) {

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getChannelId() == null) {
            return ResponseEntity.status(401).body(errorResponse("Unauthorized or no channel"));
        }

        PlaylistDTO newPlaylist = playlistService.createPlaylist(currentUser.getChannelId(), name, desc, visibility);
        return ResponseEntity.ok(successResponseWithData("Playlist created", "playlist", newPlaylist));
    }

    // Get Playlists for a Channel
    @GetMapping("/channel/{channelId}")
    public ResponseEntity<List<PlaylistDTO>> getChannelPlaylists(
            @PathVariable Integer channelId,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        boolean isOwner = currentUser != null && currentUser.getChannelId() != null
                && currentUser.getChannelId().equals(channelId);

        List<PlaylistDTO> playlists = playlistService.getPlaylistsByChannelId(channelId, isOwner);
        return ResponseEntity.ok(playlists);
    }

    // Get specific Playlist details (with videos)
    @GetMapping("/{playlistId}")
    public ResponseEntity<PlaylistDTO> getPlaylistDetails(@PathVariable Integer playlistId) {
        PlaylistDTO details = playlistService.getPlaylistDetails(playlistId);
        return ResponseEntity.ok(details);
    }

    // Add Video to Playlist
    @PostMapping("/{playlistId}/videos/{videoId}")
    public ResponseEntity<Map<String, Object>> addVideoToPlaylist(
            @PathVariable Integer playlistId,
            @PathVariable Integer videoId,
            HttpSession session) {

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getChannelId() == null) {
            return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
        }

        try {
            playlistService.addVideoToPlaylist(playlistId, videoId, currentUser.getChannelId());
            return ResponseEntity.ok(successResponse("Video added to playlist"));
        } catch (Exception e) {
            return ResponseEntity.status(403).body(errorResponse(e.getMessage()));
        }
    }

    // Remove Video from Playlist
    @DeleteMapping("/{playlistId}/videos/{videoId}")
    public ResponseEntity<Map<String, Object>> removeVideoFromPlaylist(
            @PathVariable Integer playlistId,
            @PathVariable Integer videoId,
            HttpSession session) {

        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getChannelId() == null) {
            return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
        }

        try {
            playlistService.removeVideoFromPlaylist(playlistId, videoId, currentUser.getChannelId());
            return ResponseEntity.ok(successResponse("Video removed from playlist"));
        } catch (Exception e) {
            return ResponseEntity.status(403).body(errorResponse(e.getMessage()));
        }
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
