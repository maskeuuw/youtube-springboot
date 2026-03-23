package com.springboot.mapper;

import com.springboot.dto.UserDTO;
import com.springboot.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "channelId", source = "channel.channelId")
    UserDTO toDTO(UserEntity entity);
}