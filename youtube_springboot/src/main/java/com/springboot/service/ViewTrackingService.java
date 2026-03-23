package com.springboot.service;

 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.entity.VideoViewEntity;
import com.springboot.repository.VideoRepository;
import com.springboot.repository.VideoViewRepository;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ViewTrackingService {

    private final VideoViewRepository videoViewRepository;
    private final VideoRepository videoRepository;

    private static final int COOLDOWN_MINUTES = 30;
    private static final int MIN_WATCH_SECONDS = 30;

    public boolean canCountView(Integer videoId, Integer userId, String ipAddress) {
        LocalDateTime cooldownTime = LocalDateTime.now().minusMinutes(COOLDOWN_MINUTES);
        if (userId != null) {
            return !videoViewRepository.existsByVideoVideoIdAndUserUserIdAndViewValidatedTrueAndViewTimestampAfter(
                    videoId, userId, cooldownTime);
        } else if (ipAddress != null && !ipAddress.isEmpty()) {
            return !videoViewRepository.existsByVideoVideoIdAndIpAddressAndViewValidatedTrueAndViewTimestampAfter(
                    videoId, ipAddress, cooldownTime);
        }
        return true;
    }

    public void recordQualifiedView(Integer videoId, Integer userId, String ipAddress, Integer watchSeconds) {
        if (watchSeconds < MIN_WATCH_SECONDS) return;
        if (!canCountView(videoId, userId, ipAddress)) return;

        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        video.setViewCount(video.getViewCount() + 1);
        videoRepository.save(video);

        VideoViewEntity view = new VideoViewEntity();
        view.setVideo(video);
        if (userId != null) {
            UserEntity user = new UserEntity();
            user.setUserId(userId);
            view.setUser(user);
        }
        view.setIpAddress(ipAddress);
        view.setViewDate(LocalDate.now());
        view.setViewTimestamp(LocalDateTime.now());
        view.setViewValidated(true);
        view.setWatchSeconds(watchSeconds);
        view.setCooldownUntil(LocalDateTime.now().plusMinutes(COOLDOWN_MINUTES));

        videoViewRepository.save(view);
    }

    public void recordViewAttempt(Integer videoId, Integer userId, String ipAddress) {
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        VideoViewEntity viewAttempt = new VideoViewEntity();
        viewAttempt.setVideo(video);
        if (userId != null) {
            UserEntity user = new UserEntity();
            user.setUserId(userId);
            viewAttempt.setUser(user);
        }
        viewAttempt.setIpAddress(ipAddress);
        viewAttempt.setViewDate(LocalDate.now());
        viewAttempt.setViewTimestamp(LocalDateTime.now());
        viewAttempt.setViewValidated(false);
        viewAttempt.setWatchSeconds(0);

        videoViewRepository.save(viewAttempt);
    }

    public void updateWatchTime(Integer videoId, Integer userId, String ipAddress, Integer watchSeconds) {
        videoViewRepository.findLatestUnvalidatedView(videoId, userId, ipAddress)
                .ifPresentOrElse(view -> {
                    view.setWatchSeconds(watchSeconds);
                    if (watchSeconds >= MIN_WATCH_SECONDS && !view.getViewValidated()) {
                        if (canCountView(videoId, userId, ipAddress)) {
                            VideoEntity video = view.getVideo();
                            video.setViewCount(video.getViewCount() + 1);
                            videoRepository.save(video);
                            view.setViewValidated(true);
                            view.setCooldownUntil(LocalDateTime.now().plusMinutes(COOLDOWN_MINUTES));
                        }
                    }
                    videoViewRepository.save(view);
                }, () -> {
                    recordViewAttempt(videoId, userId, ipAddress);
                    updateWatchTime(videoId, userId, ipAddress, watchSeconds);
                });
    }

    public String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    public void cleanupOldViewAttempts() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        videoViewRepository.deleteOldUnvalidatedViews(oneHourAgo);
    }
}