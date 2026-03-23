package com.springboot.entity;

import java.util.Base64;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Channel")
public class ChannelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "channel_id")
    private Integer channelId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "channel_name", nullable = false)
    private String channelName;

    @Column(name = "subscriber_count")
    private Integer subscriberCount = 0;

    @Column(name = "channel_desc")
    private String channelDesc;

    @Lob
    @Column(name = "channel_img", columnDefinition = "MEDIUMBLOB")
    private byte[] channelImg;

    @OneToMany(mappedBy = "channel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<VideoEntity> videos;

    @OneToMany(mappedBy = "subscribeChannel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SubscribeEntity> subscribers;

    @Transient
    public boolean hasImage() {
        return channelImg != null && channelImg.length > 0;
    }

    @Transient
    public String getChannelImgBase64() {
        if (!hasImage())
            return null;
        return Base64.getEncoder().encodeToString(channelImg);
    }

    @Transient
    private Integer videoCount;

    @Transient
    private List<VideoEntity> latestVideos;
}