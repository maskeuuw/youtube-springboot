package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
@Setter
public class CommentDTO {
    private Integer commentId;
    private String contents;
    private LocalDateTime commentCreatedAt;

    // User information (flattened)
    private Integer userId;
    private String userName;
    private String userChannelImgBase64;   // from user's channel image

    // Reaction data
    private String userReaction;            // "Like", "Dislike", or null
    private long likeCount;
    private long dislikeCount;

    // Nested replies (optional)
    private List<CommentDTO> replies;

    // Formatting method
    public String getFormattedDate() {
        if (commentCreatedAt == null) return "";
        return commentCreatedAt.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
    }
}