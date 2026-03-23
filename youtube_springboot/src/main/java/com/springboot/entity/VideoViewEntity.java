package com.springboot.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "video_views", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "video_id", "view_date"}))
public class VideoViewEntity {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "view_id")
    private Integer viewId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id")
    private VideoEntity video;
    
    @Column(name = "view_date")
    private LocalDate viewDate;
    
    @Column(name = "video_viewscol")
    private LocalDateTime viewTimestamp = LocalDateTime.now();
    
    @Column(name = "view_validated")  // Track if it passed 30s threshold
    private Boolean viewValidated = false;
    
    @Column(name = "watch_seconds")   // Track how long they watched
    private Integer watchSeconds = 0;
    
    @Column(name = "ip_address")      // For guest tracking
    private String ipAddress;
    
    @Column(name = "cooldown_until")  // When they can count again
    private LocalDateTime cooldownUntil;
}
