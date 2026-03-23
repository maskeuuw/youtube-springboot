package com.springboot.controller;

 
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.springboot.dto.ChannelDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.service.SearchService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam("q") String query,
            @RequestParam(value = "filter", defaultValue = "all") String filter,
            @RequestParam(value = "page", defaultValue = "1") int page) {

        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Query is empty"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("query", query);

        switch (filter) {
            case "videos":
                int videoTotal = searchService.countVideoResults(query);
                int videoPages = (int) Math.ceil(videoTotal / 10.0);
                List<VideoSummaryDTO> videos = searchService.searchVideos(query, (page - 1) * 10, 10);
                response.put("videos", videos);
                response.put("totalVideos", videoTotal);
                response.put("totalPages", videoPages);
                break;
            case "channels":
                int channelTotal = searchService.countChannelResults(query);
                int channelPages = (int) Math.ceil(channelTotal / 8.0);
                List<ChannelDTO> channels = searchService.searchChannels(query, (page - 1) * 8, 8);
                response.put("channels", channels);
                response.put("totalChannels", channelTotal);
                response.put("totalPages", channelPages);
                break;
            default: // "all"
                List<VideoSummaryDTO> limitedVideos = searchService.searchLimitedVideos(query, 5);
                List<ChannelDTO> limitedChannels = searchService.searchLimitedChannels(query, 4);
                response.put("videos", limitedVideos);
                response.put("channels", limitedChannels);
                response.put("totalVideos", searchService.countVideoResults(query));
                response.put("totalChannels", searchService.countChannelResults(query));
                break;
        }

        response.put("currentFilter", filter);
        response.put("currentPage", page);
        return ResponseEntity.ok(response);
    }
}