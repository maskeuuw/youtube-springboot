package com.springboot.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.dto.CommentDTO;
import com.springboot.dto.UserDTO;
import com.springboot.service.CommentService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // @PostMapping("/add")
    // public String addCommentForm(
    // @RequestParam Integer videoId,
    // @RequestParam String content,
    // @RequestParam(required = false) Integer parentCommentId,
    // HttpSession session,
    // Model model) {
    // try {
    // UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
    // if (currentUser == null) return "redirect:/auth/login";
    // commentService.addComment(videoId, currentUser.getUserId(), content,
    // parentCommentId);
    // return "redirect:/video/watch/" + videoId;
    // } catch (Exception e) {
    // model.addAttribute("error", "Failed to add comment: " + e.getMessage());
    // return "redirect:/video/watch/" + videoId;
    // }
    // }
    //
    // @PostMapping("/edit")
    // public String editCommentForm(
    // @RequestParam Integer commentId,
    // @RequestParam Integer videoId,
    // @RequestParam String content,
    // HttpSession session,
    // Model model) {
    // try {
    // UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
    // if (currentUser == null) return "redirect:/auth/login";
    // commentService.updateComment(commentId, currentUser.getUserId(), content);
    // return "redirect:/video/watch/" + videoId;
    // } catch (Exception e) {
    // model.addAttribute("error", "Failed to update comment: " + e.getMessage());
    // return "redirect:/video/watch/" + videoId;
    // }
    // }
    //
    // @PostMapping("/delete")
    // public String deleteCommentForm(
    // @RequestParam Integer commentId,
    // @RequestParam Integer videoId,
    // HttpSession session,
    // Model model) {
    // try {
    // UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
    // if (currentUser == null) return "redirect:/auth/login";
    // commentService.deleteComment(commentId, currentUser.getUserId());
    // return "redirect:/video/watch/" + videoId;
    // } catch (Exception e) {
    // model.addAttribute("error", "Failed to delete comment: " + e.getMessage());
    // return "redirect:/video/watch/" + videoId;
    // }
    // }

    @GetMapping("/video/{videoId}")
    public ResponseEntity<Map<String, Object>> getComments(
            @PathVariable Integer videoId,
            @RequestParam(required = false) Integer userId) {
        try {
            List<CommentDTO> comments = (userId != null)
                    ? commentService.getCommentsByVideoId(videoId, userId)
                    : commentService.getCommentsByVideoId(videoId);
            int commentCount = commentService.getCommentCount(videoId);
            Map<String, Object> response = new HashMap<>();
            response.put("comments", comments);
            response.put("commentCount", commentCount);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to load comments"));
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addComment(
            @RequestBody Map<String, Object> payload,
            HttpSession session) {
        try {
            UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Please login to comment"));
            }

            Integer videoId = payload.get("videoId") != null ? ((Number) payload.get("videoId")).intValue() : null;
            String content = (String) payload.get("content");
            Integer parentCommentId = payload.get("parentCommentId") != null
                    ? ((Number) payload.get("parentCommentId")).intValue()
                    : null;

            if (videoId == null || content == null) {
                return ResponseEntity.badRequest().body(createErrorResponse("videoId and content are required"));
            }

            CommentDTO comment = commentService.addComment(videoId, currentUser.getUserId(), content, parentCommentId);
            Map<String, Object> response = new HashMap<>();
            response.put("comment", comment);
            response.put("success", true);
            response.put("message", parentCommentId != null ? "Reply added" : "Comment added");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to add comment: " + e.getMessage()));
        }
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<Map<String, Object>> updateComment(
            @PathVariable Integer commentId,
            @RequestBody Map<String, String> payload,
            HttpSession session) {
        try {
            UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Please login to update comment"));
            }
            String content = payload.get("content");
            if (content == null) {
                return ResponseEntity.badRequest().body(createErrorResponse("content is required"));
            }
            CommentDTO updatedComment = commentService.updateComment(commentId, currentUser.getUserId(), content);
            Map<String, Object> response = new HashMap<>();
            response.put("comment", updatedComment);
            response.put("success", true);
            response.put("message", "Comment updated");
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(createErrorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update comment: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Map<String, Object>> deleteComment(
            @PathVariable Integer commentId,
            HttpSession session) {
        try {
            UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Please login to delete comment"));
            }
            boolean success = commentService.deleteComment(commentId, currentUser.getUserId());
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Comment deleted" : "Failed to delete comment");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to delete comment"));
        }
    }

    @PostMapping("/{commentId}/react")
    public ResponseEntity<Map<String, Object>> addCommentReaction(
            @PathVariable Integer commentId,
            @RequestBody Map<String, String> payload,
            HttpSession session) {
        try {
            UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Please login to react to comments"));
            }
            String reactionType = payload.get("reactionType");
            if (reactionType == null || (!reactionType.equals("Like") && !reactionType.equals("Dislike"))) {
                return ResponseEntity.badRequest().body(createErrorResponse("Invalid or missing reaction type"));
            }
            boolean success = commentService.addCommentReaction(currentUser.getUserId(), commentId, reactionType);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Reaction added" : "Failed to add reaction");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to add reaction: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{commentId}/react")
    public ResponseEntity<Map<String, Object>> removeCommentReaction(
            @PathVariable Integer commentId,
            HttpSession session) {
        try {
            UserDTO currentUser = (UserDTO) session.getAttribute("currentUser");
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Please login to remove reaction"));
            }
            boolean success = commentService.removeCommentReaction(currentUser.getUserId(), commentId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "Reaction removed" : "Failed to remove reaction");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to remove reaction"));
        }
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}