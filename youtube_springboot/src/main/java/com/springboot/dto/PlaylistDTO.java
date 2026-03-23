package com.springboot.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

@Data
public class PlaylistDTO {
    private Integer playlistId;
    private Integer channelId;
    private String channelName;
    private String playlistName;
    private String playlistDesc;
    private String playlistVisibility;
    private LocalDateTime createdAt;
    private Integer videoCount;
    private String firstVideoThumbnailBase64; // To display on the playlist card
    private List<VideoSummaryDTO> videos;

    public String getTimeAgo() {
        if (createdAt == null)
            return "Just now";
        long seconds = Duration.between(createdAt, LocalDateTime.now()).getSeconds();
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
        if (seconds < 2592000) {
            long days = seconds / 86400;
            return days + " day" + (days == 1 ? "" : "s") + " ago";
        }
        if (seconds < 31536000) {
            long months = seconds / 2592000;
            return months + " month" + (months == 1 ? "" : "s") + " ago";
        }
        long years = seconds / 31536000;
        return years + " year" + (years == 1 ? "" : "s") + " ago";
    }
}
