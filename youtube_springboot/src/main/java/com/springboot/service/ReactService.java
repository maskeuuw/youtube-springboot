package com.springboot.service;

 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.entity.ReactEntity;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.entity.ReactEntity.ReactType;
import com.springboot.repository.ReactRepository;
import com.springboot.repository.UserRepository;
import com.springboot.repository.VideoRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReactService {

    private final ReactRepository reactRepository;
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;

    public ReactEntity likeVideo(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        Optional<ReactEntity> existing = reactRepository.findByReactUserAndReactVideo(user, video);
        if (existing.isPresent()) {
            ReactEntity react = existing.get();
            if (react.getType() == ReactType.Like) {
                reactRepository.delete(react);
                return null;
            } else {
                react.setType(ReactType.Like);
                return reactRepository.save(react);
            }
        } else {
            ReactEntity react = new ReactEntity();
            react.setReactUser(user);
            react.setReactVideo(video);
            react.setType(ReactType.Like);
            return reactRepository.save(react);
        }
    }

    public ReactEntity dislikeVideo(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        Optional<ReactEntity> existing = reactRepository.findByReactUserAndReactVideo(user, video);
        if (existing.isPresent()) {
            ReactEntity react = existing.get();
            if (react.getType() == ReactType.Dislike) {
                reactRepository.delete(react);
                return null;
            } else {
                react.setType(ReactType.Dislike);
                return reactRepository.save(react);
            }
        } else {
            ReactEntity react = new ReactEntity();
            react.setReactUser(user);
            react.setReactVideo(video);
            react.setType(ReactType.Dislike);
            return reactRepository.save(react);
        }
    }

    public boolean removeReaction(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        reactRepository.findByReactUserAndReactVideo(user, video)
                .ifPresent(reactRepository::delete);
        return true;
    }

    public ReactEntity toggleLike(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        Optional<ReactEntity> existing = reactRepository.findByReactUserAndReactVideo(user, video);
        if (existing.isPresent()) {
            ReactEntity react = existing.get();
            if (react.getType() == ReactType.Like) {
                reactRepository.delete(react);
                return null;
            } else {
                react.setType(ReactType.Like);
                return reactRepository.save(react);
            }
        } else {
            ReactEntity react = new ReactEntity();
            react.setReactUser(user);
            react.setReactVideo(video);
            react.setType(ReactType.Like);
            return reactRepository.save(react);
        }
    }

    public ReactEntity toggleDislike(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        Optional<ReactEntity> existing = reactRepository.findByReactUserAndReactVideo(user, video);
        if (existing.isPresent()) {
            ReactEntity react = existing.get();
            if (react.getType() == ReactType.Dislike) {
                reactRepository.delete(react);
                return null;
            } else {
                react.setType(ReactType.Dislike);
                return reactRepository.save(react);
            }
        } else {
            ReactEntity react = new ReactEntity();
            react.setReactUser(user);
            react.setReactVideo(video);
            react.setType(ReactType.Dislike);
            return reactRepository.save(react);
        }
    }

    @Transactional(readOnly = true)
    public String getUserReaction(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));

        return reactRepository.findByReactUserAndReactVideo(user, video)
                .map(react -> react.getType().name())
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public long getLikeCount(Integer videoId) {
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
        return reactRepository.countByReactVideoAndType(video, ReactType.Like);
    }

    @Transactional(readOnly = true)
    public long getDislikeCount(Integer videoId) {
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
        return reactRepository.countByReactVideoAndType(video, ReactType.Dislike);
    }

    @Transactional(readOnly = true)
    public boolean hasUserLiked(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
        return reactRepository.existsByReactUserAndReactVideoAndType(user, video, ReactType.Like);
    }

    @Transactional(readOnly = true)
    public boolean hasUserDisliked(Integer videoId, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
        return reactRepository.existsByReactUserAndReactVideoAndType(user, video, ReactType.Dislike);
    }
}