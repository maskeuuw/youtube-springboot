package com.springboot.mapper;

import com.springboot.dto.VideoDTO;
import com.springboot.dto.VideoSummaryDTO;
import com.springboot.entity.VideoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Base64;
import java.util.List;

@Mapper(componentModel = "spring", uses = { CommentMapper.class })
public interface VideoMapper {

    // Convert byte[] to Base64 String
    @Named("videoBytesToBase64")
    default String videoBytesToBase64(byte[] bytes) {
        return bytes != null ? Base64.getEncoder().encodeToString(bytes) : null;
    }

    // Map VideoEntity to VideoDTO (detailed)
    @Mapping(target = "videoThumbnailBase64", source = "videoThumbnails", qualifiedByName = "videoBytesToBase64")
    @Mapping(target = "videoVisibility", source = "videoVisibility", qualifiedByName = "enumToString")
    @Mapping(target = "channelId", source = "channel.channelId")
    @Mapping(target = "channelName", source = "channel.channelName")
    @Mapping(target = "channelImgBase64", source = "channel.channelImg", qualifiedByName = "videoBytesToBase64")
    @Mapping(target = "categoryId", source = "category.categoryId")
    @Mapping(target = "categoryName", source = "category.categoryName")
    @Mapping(target = "comments", source = "comments")
    @Mapping(target = "liked", ignore = true) // set in service
    @Mapping(target = "disliked", ignore = true) // set in service
    @Mapping(target = "saved", ignore = true) // set in service
    @Mapping(target = "likeCount", ignore = true) // set in service
    @Mapping(target = "dislikeCount", ignore = true) // set in service
    @Mapping(target = "watchedAt", source = "watchedAt") // set in service if needed
    VideoDTO toDetailDTO(VideoEntity entity);

    // Map VideoEntity to VideoSummaryDTO (lightweight)
    @Mapping(target = "videoThumbnailBase64", source = "videoThumbnails", qualifiedByName = "videoBytesToBase64")
    @Mapping(target = "channelId", source = "channel.channelId")
    @Mapping(target = "channelName", source = "channel.channelName")
    @Mapping(target = "channelImgBase64", source = "channel.channelImg", qualifiedByName = "videoBytesToBase64")
    @Mapping(target = "categoryId", source = "category.categoryId")
    @Mapping(target = "categoryName", source = "category.categoryName")
    @Mapping(target = "watchedAt", source = "watchedAt")
    VideoSummaryDTO toSummaryDTO(VideoEntity entity);

    // List mappings
    List<VideoSummaryDTO> toSummaryDTOs(List<VideoEntity> entities);

    // Helper to convert enum to string
    @Named("enumToString")
    default String enumToString(Enum<?> enumValue) {
        return enumValue != null ? enumValue.name() : null;
    }
}