package com.springboot.mapper;

import com.springboot.dto.ReactDTO;
import com.springboot.entity.ReactEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class, VideoMapper.class})
public interface ReactMapper {

    @Mapping(target = "userId", source = "reactUser.userId")
    @Mapping(target = "videoId", source = "reactVideo.videoId")
    @Mapping(target = "type", source = "type")
    ReactDTO toDTO(ReactEntity entity);
}