package com.springboot.service;

import com.springboot.dto.PlaylistDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.entity.PlaylistEntity;
import com.springboot.entity.PlaylistVideoEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.mapper.PlaylistMapper;
import com.springboot.mapper.VideoMapper;
import com.springboot.repository.ChannelRepository;
import com.springboot.repository.PlaylistRepository;
import com.springboot.repository.PlaylistVideoRepository;
import com.springboot.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistVideoRepository playlistVideoRepository;
    private final ChannelRepository channelRepository;
    private final VideoRepository videoRepository;
    private final PlaylistMapper playlistMapper;
    private final VideoMapper videoMapper;

    @Transactional
    public PlaylistDTO createPlaylist(Integer channelId, String name, String desc, String visibilityStr) {
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new RuntimeException("Channel not found"));

        PlaylistEntity playlist = new PlaylistEntity();
        playlist.setChannel(channel);
        playlist.setPlaylistName(name);
        playlist.setPlaylistDesc(desc);

        if (visibilityStr != null && visibilityStr.equalsIgnoreCase("private")) {
            playlist.setPlaylistVisibility(PlaylistEntity.PlaylistVisibility.private_visibility);
        } else {
            playlist.setPlaylistVisibility(PlaylistEntity.PlaylistVisibility.public_visibility);
        }

        PlaylistEntity saved = playlistRepository.save(playlist);
        PlaylistDTO dto = playlistMapper.toDTO(saved);
        dto.setVideoCount(0);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<PlaylistDTO> getPlaylistsByChannelId(Integer channelId, boolean retrievePrivate) {
        List<PlaylistEntity> entities;
        if (retrievePrivate) {
            entities = playlistRepository.findByChannelChannelIdOrderByCreatedAtDesc(channelId);
        } else {
            entities = playlistRepository.findByChannelChannelIdAndPlaylistVisibilityOrderByCreatedAtDesc(
                    channelId, PlaylistEntity.PlaylistVisibility.public_visibility);
        }

        return entities.stream().map(this::enrichPlaylistDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PlaylistDTO getPlaylistDetails(Integer playlistId) {
        PlaylistEntity playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        PlaylistDTO dto = enrichPlaylistDTO(playlist);

        // Fetch videos with sorting by position
        List<PlaylistVideoEntity> playlistVideos = playlistVideoRepository
                .findByPlaylistPlaylistIdOrderByPositionAsc(playlistId);
        List<VideoSummaryDTO> videoDTOs = playlistVideos.stream()
                .map(pv -> videoMapper.toSummaryDTO(pv.getVideo()))
                .collect(Collectors.toList());

        dto.setVideos(videoDTOs);
        return dto;
    }

    @Transactional
    public void addVideoToPlaylist(Integer playlistId, Integer videoId, Integer channelId) {
        PlaylistEntity playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        // simple ownership check
        if (!playlist.getChannel().getChannelId().equals(channelId)) {
            throw new RuntimeException("Unauthorized: You do not own this playlist");
        }

        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        // Set position to the end of the list
        long currentCount = playlist.getPlaylistVideos().size();

        PlaylistVideoEntity pve = new PlaylistVideoEntity();
        pve.setPlaylist(playlist);
        pve.setVideo(video);
        pve.setPosition((int) currentCount + 1);

        playlistVideoRepository.save(pve);
    }

    @Transactional
    public void removeVideoFromPlaylist(Integer playlistId, Integer videoId, Integer channelId) {
        PlaylistEntity playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        if (!playlist.getChannel().getChannelId().equals(channelId)) {
            throw new RuntimeException("Unauthorized: You do not own this playlist");
        }

        playlistVideoRepository.deleteByPlaylistPlaylistIdAndVideoVideoId(playlistId, videoId);
    }

    // Helper method to attach videoCount and thumbnail
    private PlaylistDTO enrichPlaylistDTO(PlaylistEntity entity) {
        PlaylistDTO dto = playlistMapper.toDTO(entity);
        int count = entity.getPlaylistVideos() != null ? entity.getPlaylistVideos().size() : 0;
        dto.setVideoCount(count);

        if (count > 0) {
            // Find the video at position 1, or just the first video in the list
            VideoEntity firstVideo = entity.getPlaylistVideos().stream()
                    .min((v1, v2) -> v1.getPosition().compareTo(v2.getPosition()))
                    .map(PlaylistVideoEntity::getVideo)
                    .orElse(null);

            if (firstVideo != null && firstVideo.getVideoThumbnails() != null) {
                dto.setFirstVideoThumbnailBase64(Base64.getEncoder().encodeToString(firstVideo.getVideoThumbnails()));
            }
        }
        return dto;
    }
}
