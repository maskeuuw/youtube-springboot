package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.Duration;

@Getter
@Setter
public class VideoSummaryDTO {
    private Integer videoId;
    private String videoName;
    private String videoThumbnailBase64;
    private Integer viewCount;
    private LocalDateTime videoCreatedAt;
    private LocalDateTime watchedAt; // For history

    // Channel info (minimal)
    private Integer channelId;
    private String channelName;
    private String channelImgBase64;

    private Integer categoryId;
    private String categoryName;

    // Formatting methods (Jackson will serialize these as 'formattedViews' and
    // 'timeAgo')
    public String getFormattedViews() {
        if (viewCount == null || viewCount == 0)
            return "0 views";
        if (viewCount == 1)
            return "1 view";
        if (viewCount < 1000)
            return viewCount + " views";
        if (viewCount < 1_000_000)
            return String.format("%.1fK views", viewCount / 1000.0).replace(".0K", "K");
        return String.format("%.1fM views", viewCount / 1_000_000.0).replace(".0M", "M");
    }

    public String getTimeAgo() {
        if (videoCreatedAt == null)
            return "Just now";
        long seconds = Duration.between(videoCreatedAt, LocalDateTime.now()).getSeconds();
        if (seconds < 60)
            return "Just now";
        if (seconds < 3600) {
            long min = seconds / 60;
            return min + " minute" + (min == 1 ? "" : "s") + " ago";
        }
        if (seconds < 86400) {
            long hr = seconds / 3600;
            return hr + " hour" + (hr == 1 ? "" : "s") + " ago";
        }
        if (seconds < 2592000) { // 30 days
            long days = seconds / 86400;
            return days + " day" + (days == 1 ? "" : "s") + " ago";
        }
        if (seconds < 31536000) { // 365 days
            long months = seconds / 2592000;
            return months + " month" + (months == 1 ? "" : "s") + " ago";
        }
        long years = seconds / 31536000;
        return years + " year" + (years == 1 ? "" : "s") + " ago";
    }
}