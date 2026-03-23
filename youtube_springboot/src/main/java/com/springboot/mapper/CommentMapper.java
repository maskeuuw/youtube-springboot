package com.springboot.mapper;

import com.springboot.dto.CommentDTO;
import com.springboot.entity.CommentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Base64;
import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface CommentMapper {

    @Named("commentBytesToBase64")
    default String commentBytesToBase64(byte[] bytes) {
        return bytes != null ? Base64.getEncoder().encodeToString(bytes) : null;
    }

    @Mapping(target = "userId", source = "commentUser.userId")
    @Mapping(target = "userName", source = "commentUser.userName")
    @Mapping(target = "userChannelImgBase64", source = "commentUser.channel.channelImg", qualifiedByName = "commentBytesToBase64")
    @Mapping(target = "userReaction", source  = "userReaction")    // set in service
    @Mapping(target = "likeCount", source  = "likeCount")       // set in service
    @Mapping(target = "dislikeCount", source  = "dislikeCount")    // set in service
    @Mapping(target = "replies", source = "replies")    // will use same mapper recursively
    CommentDTO toDTO(CommentEntity entity);

    List<CommentDTO> toDTOs(List<CommentEntity> entities);
}