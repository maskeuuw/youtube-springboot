package com.springboot.mapper;

import com.springboot.dto.PlaylistDTO;
import com.springboot.entity.PlaylistEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlaylistMapper {

    @Mapping(target = "channelId", source = "channel.channelId")
    @Mapping(target = "channelName", source = "channel.channelName")
    @Mapping(target = "playlistVisibility", source = "playlistVisibility", qualifiedByName = "enumToStr")
    @Mapping(target = "videoCount", ignore = true) // Set manually in service
    @Mapping(target = "firstVideoThumbnailBase64", ignore = true) // Set manually in service
    @Mapping(target = "videos", ignore = true) // Set manually in service if needed
    PlaylistDTO toDTO(PlaylistEntity entity);

    List<PlaylistDTO> toDTOs(List<PlaylistEntity> entities);

    @Named("enumToStr")
    default String enumToStr(Enum<?> enumValue) {
        return enumValue != null ? enumValue.name() : null;
    }
}
