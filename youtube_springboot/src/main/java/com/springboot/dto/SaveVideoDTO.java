package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class SaveVideoDTO {
    private Integer saveVideoId;
    private Integer videoId;
    private Integer userId;
    private LocalDateTime savedAt;
}