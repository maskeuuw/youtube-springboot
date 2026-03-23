package com.springboot.entity;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Video")
public class VideoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "video_id")
    private Integer videoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "channel_id")
    private ChannelEntity channel;

    @Column(name = "video_name")
    private String videoName;

    @Column(name = "video_desc")
    private String videoDesc;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "video_created_at", nullable = false)
    private LocalDateTime videoCreatedAt = LocalDateTime.now();

    @Lob
    @Column(name = "video_thumbnails",columnDefinition = "MEDIUMBLOB")
    private byte[] videoThumbnails;

    @Enumerated(EnumType.STRING)
    @Column(name = "video_visibility")
    private VideoVisibility videoVisibility;

    @OneToMany(mappedBy = "commentVideo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CommentEntity> comments;

    @OneToMany(mappedBy = "reactVideo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ReactEntity> reacts;

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SaveVideoEntity> savedByUsers;

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<VideoViewEntity> videoViews;

    public enum VideoVisibility {
        public_visibility, private_visibility
    }
    
    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    @Transient
    private LocalDateTime watchedAt;
    
    @Transient
    private boolean liked;

    @Transient
    private boolean disliked;

    @Transient
    private long likeCount;          // if not already present

    @Transient
    private String channelImgBase64;
    
    @Transient
    private String userReaction;
}