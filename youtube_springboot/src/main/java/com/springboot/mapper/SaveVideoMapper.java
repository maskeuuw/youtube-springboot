package com.springboot.mapper;

import com.springboot.dto.SaveVideoDTO;
import com.springboot.entity.SaveVideoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {VideoMapper.class, UserMapper.class})
public interface SaveVideoMapper {

    @Mapping(target = "videoId", source = "video.videoId")
    @Mapping(target = "userId", source = "user.userId")
    SaveVideoDTO toDTO(SaveVideoEntity entity);
}