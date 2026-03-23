package com.springboot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import com.springboot.dto.VideoDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.entity.ReactEntity.ReactType;
import com.springboot.mapper.VideoMapper;
import com.springboot.repository.ChannelRepository;
import com.springboot.repository.VideoRepository;
import com.springboot.repository.CategoryRepository;
import com.springboot.repository.ReactRepository;
import com.springboot.repository.SaveVideoRepository;
import com.springboot.repository.UserRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VideoService {

    private final VideoRepository videoRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ReactRepository reactRepository;
    private final SaveVideoRepository saveVideoRepository;
    private final VideoMapper videoMapper;
    // private final String UPLOAD_DIRECTORY = "D:/YoutubeSpringMVCvideoupload/";
    @Value("${video.storage.location}")
    private String UPLOAD_DIRECTORY;

    public VideoEntity uploadVideo(Integer channelId, String title, String description,
            String visibility, Integer categoryId, MultipartFile videoFile,
            MultipartFile thumbnailFile) throws IOException {
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        String videoFilePath = null;
        if (videoFile != null && !videoFile.isEmpty()) {
            String directory = UPLOAD_DIRECTORY.endsWith("/") || UPLOAD_DIRECTORY.endsWith("\\") ? UPLOAD_DIRECTORY
                    : UPLOAD_DIRECTORY + "/";
            java.io.File uploadDir = new java.io.File(directory);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            String originalFilename = videoFile.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFilename = System.currentTimeMillis() + "_" +
                    java.util.UUID.randomUUID().toString().substring(0, 8) + fileExtension;
            videoFilePath = directory + uniqueFilename;
            videoFile.transferTo(new java.io.File(videoFilePath));
        }

        VideoEntity video = new VideoEntity();
        video.setChannel(channel);
        video.setVideoName(title);
        video.setVideoDesc(description);
        video.setVideoUrl(videoFilePath);
        video.setViewCount(0);
        video.setVideoCreatedAt(LocalDateTime.now());
        // video.setVideoVisibility("public".equals(visibility) ?
        // VideoEntity.VideoVisibility.public_visibility
        // : VideoEntity.VideoVisibility.private_visibility);

        // FIXED: Map visibility correctly
        VideoEntity.VideoVisibility vis;
        if ("public".equalsIgnoreCase(visibility) || "public_visibility".equalsIgnoreCase(visibility)) {
            vis = VideoEntity.VideoVisibility.public_visibility;
        } else {
            vis = VideoEntity.VideoVisibility.private_visibility;
        }
        video.setVideoVisibility(vis);

        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            video.setVideoThumbnails(thumbnailFile.getBytes());
        }

        if (categoryId != null) {
            com.springboot.entity.CategoryEntity cat = categoryRepository.findById(categoryId)
                    .orElse(null);
            video.setCategory(cat);
        }

        return videoRepository.save(video);
    }

    public VideoEntity saveVideo(VideoEntity video) {
        return videoRepository.save(video);
    }

    @Transactional(readOnly = true)
    public VideoEntity getVideoEntityById(Integer videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
    }

    @Transactional(readOnly = true)
    public VideoDTO getVideoById(Integer videoId, Integer userId) {
        VideoEntity video = getVideoEntityById(videoId);
        VideoDTO dto = videoMapper.toDetailDTO(video);

        dto.setLikeCount(videoRepository.countReactionsByVideoIdAndType(videoId, ReactType.Like));
        dto.setDislikeCount(videoRepository.countReactionsByVideoIdAndType(videoId, ReactType.Dislike));

        if (userId != null) {
            UserEntity user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                dto.setLiked(reactRepository.existsByReactUserAndReactVideoAndType(user, video, ReactType.Like));
                dto.setDisliked(reactRepository.existsByReactUserAndReactVideoAndType(user, video, ReactType.Dislike));
                dto.setSaved(saveVideoRepository.existsByUserUserIdAndVideoVideoId(userId, videoId));
            }
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getAllVideos() {
        List<VideoEntity> videos = videoRepository
                .findByVideoVisibilityOrderByVideoCreatedAtDesc(VideoEntity.VideoVisibility.public_visibility);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getVideosByCategory(String categoryName) {
        List<VideoEntity> videos = videoRepository
                .findByCategoryCategoryNameAndVideoVisibilityOrderByVideoCreatedAtDesc(categoryName,
                        VideoEntity.VideoVisibility.public_visibility);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getVideosByCategoryId(Integer categoryId) {
        List<VideoEntity> videos = videoRepository
                .findByCategoryCategoryIdAndVideoVisibilityOrderByVideoCreatedAtDesc(categoryId,
                        VideoEntity.VideoVisibility.public_visibility);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getVideosByChannelId(Integer channelId) {
        List<VideoEntity> videos = videoRepository.findByChannelChannelIdOrderByVideoCreatedAtDesc(channelId);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getAllVideosByChannelId(Integer channelId) {
        List<VideoEntity> videos = videoRepository.findByChannelChannelIdOrderByVideoCreatedAtDesc(channelId);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getPublicVideosByChannelId(Integer channelId) {
        List<VideoEntity> videos = videoRepository.findByChannelChannelIdAndVideoVisibilityOrderByVideoCreatedAtDesc(
                channelId, VideoEntity.VideoVisibility.public_visibility);
        return videoMapper.toSummaryDTOs(videos);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> searchVideos(String query) {
        List<VideoEntity> videos = videoRepository.searchVideos("%" + query + "%");
        return videoMapper.toSummaryDTOs(videos);
    }

    public void incrementViewCount(Integer videoId) {
        videoRepository.incrementViewCount(videoId);
    }

    public void incrementViewCountIfNew(Integer videoId, Integer userId) {
        // This should be handled by ViewTrackingService
        incrementViewCount(videoId);
    }

    public VideoEntity updateVideo(Integer videoId, String title, String description,
            String visibility, MultipartFile thumbnailFile) throws IOException {
        VideoEntity video = getVideoEntityById(videoId);
        video.setVideoName(title);
        video.setVideoDesc(description);
        video.setVideoVisibility(
                "public".equalsIgnoreCase(visibility) || "public_visibility".equalsIgnoreCase(visibility)
                        ? VideoEntity.VideoVisibility.public_visibility
                        : VideoEntity.VideoVisibility.private_visibility);
        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            video.setVideoThumbnails(thumbnailFile.getBytes());
        }
        return videoRepository.save(video);
    }

    public void deleteVideo(Integer videoId) {
        if (!videoRepository.existsById(videoId)) {
            throw new IllegalArgumentException("Video not found");
        }
        videoRepository.deleteById(videoId);
    }

    @Transactional(readOnly = true)
    public Integer getVideoCountByChannelId(Integer channelId) {
        return videoRepository.countByChannelIdAndVisibility(channelId, VideoEntity.VideoVisibility.public_visibility);
    }

    @Transactional(readOnly = true)
    public Long getTotalViewsByChannelId(Integer channelId) {
        return videoRepository.sumViewsByChannelIdAndVisibility(channelId,
                VideoEntity.VideoVisibility.public_visibility);
    }

    @Transactional(readOnly = true)
    public int[] getVideoReactionCounts(Integer videoId) {
        int likes = videoRepository.countReactionsByVideoIdAndType(videoId, ReactType.Like);
        int dislikes = videoRepository.countReactionsByVideoIdAndType(videoId, ReactType.Dislike);
        return new int[] { likes, dislikes };
    }

    @Transactional(readOnly = true)
    public String getUserVideoReaction(Integer userId, Integer videoId) {
        return videoRepository.findUserReactionType(userId, videoId)
                .map(ReactType::name)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<VideoSummaryDTO> getSidebarVideos(Integer currentVideoId, Integer channelId, Integer userId) {
        List<VideoEntity> videos = videoRepository.findSidebarRecommendations(currentVideoId, channelId,
                PageRequest.of(0, 10));
        return videoMapper.toSummaryDTOs(videos);
    }

    public Integer getVideoDuration(Integer videoId) {
        // Placeholder – implement as needed
        return 240;
    }
}