package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class ChannelDTO {
    private Integer channelId;
    private String channelName;
    private String channelDesc;
    private String channelImgBase64;
    private Integer subscriberCount;
    private Integer videoCount;          // computed from videos list
    private boolean verified;             // optional flag

    // For channel homepage (latest videos)
    private List<VideoSummaryDTO> latestVideos;

    // Helper method (optional)
    public boolean hasImage() {
        return channelImgBase64 != null && !channelImgBase64.isEmpty();
    }
}