package com.springboot.service;
 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.SaveVideoEntity;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.mapper.VideoMapper;
import com.springboot.repository.SaveVideoRepository;
import com.springboot.repository.UserRepository;
import com.springboot.repository.VideoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveVideoService {

    private final SaveVideoRepository saveVideoRepository;
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;
    private final VideoMapper videoMapper;

    public SaveVideoEntity saveVideo(SaveVideoEntity saveVideo) {
        return saveVideoRepository.save(saveVideo);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getSavedVideos(Integer userId) {
        List<VideoEntity> videos = saveVideoRepository.findSavedVideosByUserId(userId);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public boolean isVideoSaved(Integer userId, Integer videoId) {
        return saveVideoRepository.existsByUserUserIdAndVideoVideoId(userId, videoId);
    }

    public boolean saveVideoForUser(Integer userId, Integer videoId) {
        if (isVideoSaved(userId, videoId)) {
            return false;
        }
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        SaveVideoEntity saveVideo = new SaveVideoEntity();
        saveVideo.setUser(user);
        saveVideo.setVideo(video);
        saveVideo.setSavedAt(LocalDateTime.now());

        saveVideoRepository.save(saveVideo);
        return true;
    }

    public boolean removeSavedVideo(Integer userId, Integer videoId) {
        return saveVideoRepository.deleteByUserIdAndVideoId(userId, videoId) > 0;
    }

    public boolean toggleSaveVideo(Integer userId, Integer videoId) {
        if (isVideoSaved(userId, videoId)) {
            return removeSavedVideo(userId, videoId);
        } else {
            return saveVideoForUser(userId, videoId);
        }
    }

    @Transactional(readOnly = true)
    public int getSavedVideoCount(Integer userId) {
        return saveVideoRepository.countByUserUserId(userId);
    }

    public void clearAllSavedVideos(Integer userId) {
        saveVideoRepository.deleteAllByUserId(userId);
    }
}