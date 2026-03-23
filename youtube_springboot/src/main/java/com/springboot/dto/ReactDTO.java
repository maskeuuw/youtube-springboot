package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReactDTO {
    private Integer reactId;
    private Integer userId;
    private Integer videoId;
    private String type; // "Like" or "Dislike"
}