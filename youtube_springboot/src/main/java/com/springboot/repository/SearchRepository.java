package com.springboot.repository;

import java.util.List;

import com.springboot.entity.ChannelEntity;
import com.springboot.entity.VideoEntity;


public interface SearchRepository {
	List<VideoEntity> searchVideos(String searchQuery, int offset, int limit);
    
    List<ChannelEntity> searchChannels(String searchQuery, int offset, int limit);
    
    List<String> getSearchSuggestions(String prefix);
    
    List<String> getTrendingSearches(int limit);
    
    int countVideoResults(String searchQuery);
    
    int countChannelResults(String searchQuery);
    
    List<VideoEntity> findVideosWithChannelByIds(List<Integer> ids);
    
    List<Integer> searchVideoIds(String searchQuery, int offset, int limit);
}
