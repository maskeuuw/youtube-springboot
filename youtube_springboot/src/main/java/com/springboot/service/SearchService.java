package com.springboot.service;
 
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.dto.ChannelDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.mapper.ChannelMapper;
import com.springboot.mapper.VideoMapper;
import com.springboot.repository.ChannelRepository;
import com.springboot.repository.VideoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SearchService {

    private final VideoRepository videoRepository;
    private final ChannelRepository channelRepository;
    private final VideoMapper videoMapper;
    private final ChannelMapper channelMapper;

    public List<VideoSummaryDTO> searchVideos(String searchQuery, int offset, int limit) {
        Pageable pageable = PageRequest.of(offset / limit, limit);
        List<VideoEntity> videos = videoRepository.searchVideos("%" + searchQuery + "%", pageable).getContent();
        return videoMapper.toSummaryDTOs(videos);
    }

    public List<ChannelDTO> searchChannels(String searchQuery, int offset, int limit) {
        Pageable pageable = PageRequest.of(offset / limit, limit);
        List<ChannelEntity> channels = channelRepository.searchChannels("%" + searchQuery + "%", pageable).getContent();
        return channelMapper.toDTOs(channels);
    }

    public List<VideoSummaryDTO> searchLimitedVideos(String searchQuery, int limit) {
        return searchVideos(searchQuery, 0, limit);
    }

    public List<ChannelDTO> searchLimitedChannels(String searchQuery, int limit) {
        return searchChannels(searchQuery, 0, limit);
    }

    public List<String> getSearchSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();
        Pageable pageable = PageRequest.of(0, 5);
        suggestions.addAll(videoRepository.findVideoNameSuggestions(prefix + "%", pageable));
        suggestions.addAll(channelRepository.findChannelNameSuggestions(prefix + "%", pageable));
        return suggestions.stream().distinct().limit(10).collect(Collectors.toList());
    }

    public List<String> getTrendingSearches(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return videoRepository.findTrendingVideoNames(pageable);
    }

    public int countVideoResults(String searchQuery) {
        return (int) videoRepository.countSearchResults("%" + searchQuery + "%");
    }

    public int countChannelResults(String searchQuery) {
        return (int) channelRepository.countSearchResults("%" + searchQuery + "%");
    }
}