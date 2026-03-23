package com.springboot.service;
 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.ReactEntity;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.mapper.VideoMapper;
import com.springboot.repository.ReactRepository;
import com.springboot.repository.UserRepository;
import com.springboot.repository.VideoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class LikedVideoService {

    private final ReactRepository reactRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    private final VideoMapper videoMapper;

    public List<VideoSummaryDTO> getLikedVideos(Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<VideoEntity> videos = reactRepository.findByReactUser(user).stream()
                .filter(react -> react.getType() == ReactEntity.ReactType.Like)
                .map(ReactEntity::getReactVideo)
                .collect(Collectors.toList());
        return videoMapper.toSummaryDTOs(videos);
    }

    public long getLikedCount(Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return reactRepository.findByReactUser(user).stream()
                .filter(react -> react.getType() == ReactEntity.ReactType.Like)
                .count();
    }

    public boolean removeLikedVideo(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId).orElse(null);
        if (video == null) return false;
        Optional<ReactEntity> react = reactRepository.findByReactUserAndReactVideo(user, video);
        if (react.isPresent() && react.get().getType() == ReactEntity.ReactType.Like) {
            reactRepository.delete(react.get());
            return true;
        }
        return false;
    }

    public boolean clearAllLikedVideos(Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<ReactEntity> likes = reactRepository.findByReactUser(user).stream()
                .filter(react -> react.getType() == ReactEntity.ReactType.Like)
                .collect(Collectors.toList());
        reactRepository.deleteAll(likes);
        return true;
    }

    public boolean isVideoLiked(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId).orElse(null);
        VideoEntity video = videoRepository.findById(videoId).orElse(null);
        return user != null && video != null && reactRepository.existsByReactUserAndReactVideoAndType(user, video, ReactEntity.ReactType.Like);
    }

    public boolean likeVideo(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        reactRepository.findByReactUserAndReactVideo(user, video)
                .filter(react -> react.getType() == ReactEntity.ReactType.Dislike)
                .ifPresent(reactRepository::delete);

        if (!reactRepository.existsByReactUserAndReactVideoAndType(user, video, ReactEntity.ReactType.Like)) {
            ReactEntity like = new ReactEntity();
            like.setReactUser(user);
            like.setReactVideo(video);
            like.setType(ReactEntity.ReactType.Like);
            reactRepository.save(like);
        }
        return true;
    }

    public boolean unlikeVideo(Integer videoId, Integer userId) {
        return removeLikedVideo(videoId, userId);
    }
}