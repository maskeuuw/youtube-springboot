package com.springboot.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.dto.VideoSummaryDTO;
import com.springboot.service.VideoService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HomeController {

    private final VideoService videoService;

//    @GetMapping("/videos")
//    public ResponseEntity<List<VideoSummaryDTO>> getHomeVideos() {
//        List<VideoSummaryDTO> videos = videoService.getAllVideos();
//        return ResponseEntity.ok(videos);
//    }
}