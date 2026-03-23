package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
@Setter
public class VideoDTO extends VideoSummaryDTO {
    private Integer videoId;
    private String videoName;
    private String videoDesc;
    private Integer viewCount;
    private String videoUrl;
    private LocalDateTime videoCreatedAt;
    private String videoThumbnailBase64; // from byte[] -> Base64
    private String videoVisibility; // enum as String

    // Channel information (flattened)
    private Integer channelId;
    private String channelName;
    private String channelImgBase64;

    // User interaction flags (set by service based on current user)
    private boolean liked;
    private boolean disliked;
    private boolean saved;
    private long likeCount;
    private long dislikeCount;

    // For watch history page (optional)
    private LocalDateTime watchedAt;

    // Nested comments (only for detail view, can be null)
    private List<CommentDTO> comments;

    // --- Formatting methods ---

    public String getFormattedDate() {
        if (videoCreatedAt == null)
            return "";
        return videoCreatedAt.format(DateTimeFormatter.ofPattern("d MMM, yyyy"));
    }

    public String getFormattedLikeCount() {
        return formatCount(likeCount);
    }

    public String getFormattedDislikeCount() {
        return formatCount(dislikeCount);
    }

    private String formatCount(long count) {
        if (count >= 1_000_000) {
            return String.format("%.1fM", count / 1_000_000.0);
        } else if (count >= 1000) {
            return String.format("%.1fK", count / 1000.0);
        }
        return String.valueOf(count);
    }

    public String getFormattedWatchedTime() {
        if (watchedAt == null)
            return "Recently";
        LocalDateTime now = LocalDateTime.now();
        long hours = Duration.between(watchedAt, now).toHours();

        if (hours < 1) {
            long minutes = Duration.between(watchedAt, now).toMinutes();
            return minutes + " minute" + (minutes != 1 ? "s" : "") + " ago";
        } else if (hours < 24) {
            return hours + " hour" + (hours != 1 ? "s" : "") + " ago";
        } else {
            long days = hours / 24;
            return days + " day" + (days != 1 ? "s" : "") + " ago";
        }
    }
}