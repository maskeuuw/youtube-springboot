package com.springboot.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpRange;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.CommentDTO;
import com.springboot.dto.VideoDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.dto.UserDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.service.CommentService;
import com.springboot.service.HistoryService;
import com.springboot.service.VideoService;
import com.springboot.service.ViewTrackingService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.*;

import org.springframework.core.io.Resource;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private static final int BUFFER_SIZE = 1024 * 64; // 64KB
    private static final Logger LOGGER = Logger.getLogger(VideoController.class.getName());

    private final VideoService videoService;
    private final CommentService commentService;
    private final HistoryService historyService;
    private final ViewTrackingService viewTrackingService;

    @GetMapping
    public ResponseEntity<List<VideoSummaryDTO>> getAllVideos(@RequestParam(required = false) String search,
            @RequestParam(required = false) Integer categoryId) {
        if (search != null && !search.trim().isEmpty()) {
            return ResponseEntity.ok(videoService.searchVideos(search));
        }
        if (categoryId != null) {
            return ResponseEntity.ok(videoService.getVideosByCategoryId(categoryId));
        }
        return ResponseEntity.ok(videoService.getAllVideos());
    }

    @GetMapping("/{videoId}")
    public ResponseEntity<VideoDTO> getVideo(@PathVariable Integer videoId,
            @RequestParam(required = false) Integer userId) {
        VideoDTO video = videoService.getVideoById(videoId, userId);
        return video != null ? ResponseEntity.ok(video) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{videoId}/comments")
    public ResponseEntity<List<CommentDTO>> getComments(@PathVariable Integer videoId,
            @RequestParam(required = false) Integer userId) {
        List<CommentDTO> comments = commentService.getCommentsByVideoId(videoId, userId);
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/{videoId}/comments")
    public ResponseEntity<Map<String, Object>> addComment(@PathVariable Integer videoId,
            @RequestBody Map<String, Object> payload,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }

        String content = (String) payload.get("content");
        if (content == null || content.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(errorResponse("Content is required"));
        }

        Integer parentCommentId = null;
        if (payload.get("parentCommentId") != null) {
            parentCommentId = ((Number) payload.get("parentCommentId")).intValue();
        }

        CommentDTO comment = commentService.addComment(videoId, currentUser.getUserId(), content, parentCommentId);
        return ResponseEntity.ok(successResponseWithData("Comment added", "comment", comment));
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> updateComment(@PathVariable Integer commentId,
            @RequestBody Map<String, String> payload,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }

        String content = payload.get("content");
        if (content == null || content.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(errorResponse("Content is required"));
        }

        CommentDTO updated = commentService.updateComment(commentId, currentUser.getUserId(), content);
        return ResponseEntity.ok(successResponseWithData("Comment updated", "comment", updated));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Integer commentId,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return ResponseEntity.status(401).body(errorResponse("User not logged in"));
        }
        commentService.deleteComment(commentId, currentUser.getUserId());
        return ResponseEntity.ok(successResponse("Comment deleted"));
    }

    @GetMapping("/{videoId}/recommendations")
    public ResponseEntity<List<VideoSummaryDTO>> getRecommendations(@PathVariable Integer videoId,
            @RequestParam Integer channelId,
            @RequestParam(required = false) Integer userId) {
        List<VideoSummaryDTO> recommendations = videoService.getSidebarVideos(videoId, channelId, userId);
        return ResponseEntity.ok(recommendations);
    }

    @PostMapping("/{videoId}/view")
    public ResponseEntity<Map<String, Object>> recordView(@PathVariable Integer videoId,
            @RequestBody(required = false) Map<String, Object> payload,
            HttpServletRequest request,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        Integer userId = currentUser != null ? currentUser.getUserId() : null;
        String ip = request.getRemoteAddr();

        Integer watchSeconds = 0;
        if (payload != null && payload.get("watchSeconds") != null) {
            watchSeconds = ((Number) payload.get("watchSeconds")).intValue();
        }

        viewTrackingService.recordQualifiedView(videoId, userId, ip, watchSeconds);
        return ResponseEntity.ok(successResponse("View recorded"));
    }

    @PostMapping("/{videoId}/history")
    public ResponseEntity<Map<String, Object>> addToHistory(@PathVariable Integer videoId,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
        Integer userId = currentUser != null ? currentUser.getUserId() : null;
        historyService.addToHistory(videoId, userId, request, response);
        return ResponseEntity.ok(successResponse("Added to history"));
    }

    // @GetMapping("/stream")
    // public void streamVideo(@RequestParam Integer videoId,
    // HttpServletRequest request,
    // HttpServletResponse response) throws IOException {
    //
    // VideoEntity video = videoService.getVideoEntityById(videoId);
    //
    // if (video == null || video.getVideoUrl() == null) {
    // response.sendError(HttpServletResponse.SC_NOT_FOUND, "Video not found");
    // return;
    // }
    //
    // File videoFile = new File(video.getVideoUrl());
    // if (!videoFile.exists()) {
    // LOGGER.severe("File not found on disk: " + videoFile.getAbsolutePath());
    // response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not on server");
    // return;
    // }
    //
    // long fileLength = videoFile.length();
    // String mimeType =
    // request.getServletContext().getMimeType(videoFile.getName());
    // if (mimeType == null)
    // mimeType = "video/mp4";
    //
    // // --- HANDLE RANGE HEADER (Seeking support) ---
    // String range = request.getHeader("Range");
    // long startByte = 0;
    // long endByte = fileLength - 1;
    // long contentLength = fileLength;
    // int responseStatus = HttpServletResponse.SC_OK;
    //
    // if (range != null && range.startsWith("bytes=")) {
    // try {
    // String[] rangeParts = range.substring(6).split("-");
    // startByte = Long.parseLong(rangeParts[0].trim());
    // if (rangeParts.length > 1 && !rangeParts[1].isEmpty()) {
    // endByte = Long.parseLong(rangeParts[1].trim());
    // }
    //
    // if (startByte < fileLength) {
    // if (endByte >= fileLength)
    // endByte = fileLength - 1;
    // responseStatus = HttpServletResponse.SC_PARTIAL_CONTENT;
    // contentLength = endByte - startByte + 1;
    // response.setHeader("Content-Range", "bytes " + startByte + "-" + endByte +
    // "/" + fileLength);
    // }
    // } catch (NumberFormatException e) {
    // LOGGER.warning("Invalid Range: " + range);
    // }
    // }
    //
    // // --- SET HEADERS ---
    // response.setStatus(responseStatus);
    // response.setContentType(mimeType);
    // response.setHeader("Content-Length", String.valueOf(contentLength));
    // response.setHeader("Accept-Ranges", "bytes");
    //
    // // --- STREAM CONTENT ---
    // try (RandomAccessFile fileAccess = new RandomAccessFile(videoFile, "r");
    // OutputStream out = response.getOutputStream()) {
    //
    // fileAccess.seek(startByte);
    // byte[] buffer = new byte[BUFFER_SIZE];
    // long bytesRemaining = contentLength;
    //
    // while (bytesRemaining > 0) {
    // int toRead = (int) Math.min(BUFFER_SIZE, bytesRemaining);
    // int bytesRead = fileAccess.read(buffer, 0, toRead);
    // if (bytesRead == -1)
    // break;
    //
    // out.write(buffer, 0, bytesRead);
    // bytesRemaining -= bytesRead;
    // }
    // out.flush();
    // } catch (IOException e) {
    // // Handle client disconnect (user closed tab or skipped ahead)
    // LOGGER.info("Streaming interrupted (expected behavior): " + e.getMessage());
    // }
    // }

    @GetMapping("/stream")
    public ResponseEntity<?> streamVideo(
            @RequestParam Integer videoId,
            @RequestHeader(value = "Range", required = false) String rangeHeader,
            HttpSession session,
            HttpServletRequest request) throws IOException {

        // 1. Fetch video entity using existing service logic
        VideoEntity video = videoService.getVideoEntityById(videoId);
        if (video == null || video.getVideoUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        // 2. Access control based on visibility
        UserDTO currentUser = (UserDTO) session.getAttribute("currentUser"); //

        // Check if video is public (Assuming VideoVisibility is defined in your entity)
        boolean isPublic = video.getVideoVisibility() == VideoEntity.VideoVisibility.public_visibility;

        if (!isPublic) {
            // Private video: must be logged in
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // Check if the current user owns the channel
            ChannelEntity channel = video.getChannel();
            boolean isOwner = (channel != null && channel.getUser() != null &&
                    currentUser.getUserId().equals(channel.getUser().getUserId()));

            if (!isOwner) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }

        // 3. Prepare File Resource
        File videoFile = new File(video.getVideoUrl());
        if (!videoFile.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource videoResource = new FileSystemResource(videoFile);
        String contentType = request.getServletContext().getMimeType(videoFile.getName());
        if (contentType == null)
            contentType = "video/mp4";

        // // 4. Handle Streaming Logic (Partial vs Full)
        // if (rangeHeader == null) {
        // // Return full video
        // return ResponseEntity.ok()
        // .contentType(MediaType.parseMediaType(contentType))
        // .contentLength(videoFile.length())
        // .header(HttpHeaders.ACCEPT_RANGES, "bytes")
        // .body(videoResource);
        // }
        //
        // // Parse and return partial content (Seeking support)
        // List<HttpRange> ranges = HttpRange.parseRanges(rangeHeader);
        // if (ranges.isEmpty())
        // return ResponseEntity.badRequest().build();
        //
        // HttpRange range = ranges.get(0);
        // long start = range.getRangeStart(videoFile.length());
        // long end = range.getRangeEnd(videoFile.length());
        // long contentLength = end - start + 1;
        //
        // ResourceRegion region = new ResourceRegion(videoResource, start,
        // contentLength);

        // return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
        // .contentType(MediaType.parseMediaType(contentType))
        // .header(HttpHeaders.ACCEPT_RANGES, "bytes")
        // .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" +
        // videoFile.length())
        // .contentLength(contentLength)
        // .body(region);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(videoFile.length())
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(videoResource);
    }

    @GetMapping("/thumbnail/{videoId}")
    public void getThumbnail(@PathVariable Integer videoId, HttpServletResponse response) throws IOException {
        VideoDTO video = videoService.getVideoById(videoId, null);
        if (video != null && video.getVideoThumbnailBase64() != null) {
            byte[] imageBytes = java.util.Base64.getDecoder().decode(video.getVideoThumbnailBase64());
            response.setContentType("image/jpeg");
            response.getOutputStream().write(imageBytes);
        } else {
            response.sendRedirect("/default-thumbnail.jpg");
        }
    }

    // ... edit, update, delete video endpoints (similar pattern) ...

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