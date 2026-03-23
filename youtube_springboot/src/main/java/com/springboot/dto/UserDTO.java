package com.springboot.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {
    private Integer userId;
    private String userName;
    private String userEmail;
    private String userRole;
    private String userStatus;
    private Integer channelId;
    // Do NOT include password!
}