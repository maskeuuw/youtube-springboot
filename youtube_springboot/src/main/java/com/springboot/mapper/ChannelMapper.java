package com.springboot.mapper;

import com.springboot.dto.ChannelDTO;
import com.springboot.entity.ChannelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Base64;

@Mapper(componentModel = "spring")
public interface ChannelMapper {

    @Named("channelBytesToBase64")
    default String channelBytesToBase64(byte[] bytes) {
        return bytes != null ? Base64.getEncoder().encodeToString(bytes) : null;
    }

    @Mapping(target = "channelImgBase64", source = "channelImg", qualifiedByName = "channelBytesToBase64")
    @Mapping(target = "videoCount", ignore = true)      // computed in service
    @Mapping(target = "latestVideos", ignore = true)    // fetched separately in service
    @Mapping(target = "verified", ignore = true)        // business logic in service
    ChannelDTO toDTO(ChannelEntity entity);
    
    java.util.List<ChannelDTO> toDTOs(java.util.List<ChannelEntity> entities);

    default java.util.List<com.springboot.dto.VideoSummaryDTO> toSummaryDTOs(java.util.List<com.springboot.entity.VideoEntity> entities) {
        if (entities == null) return null;
        return entities.stream().map(e -> {
            com.springboot.dto.VideoSummaryDTO dto = new com.springboot.dto.VideoSummaryDTO();
            dto.setVideoId(e.getVideoId());
            dto.setVideoName(e.getVideoName());
            dto.setViewCount(e.getViewCount());
            dto.setVideoCreatedAt(e.getVideoCreatedAt());
            if (e.getVideoThumbnails() != null) {
                dto.setVideoThumbnailBase64(java.util.Base64.getEncoder().encodeToString(e.getVideoThumbnails()));
            }
            return dto;
        }).collect(java.util.stream.Collectors.toList());
    }
}