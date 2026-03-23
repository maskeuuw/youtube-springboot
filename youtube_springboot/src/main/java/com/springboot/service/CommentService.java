package com.springboot.service;
 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.entity.CommentEntity;
import com.springboot.entity.CommentReactionEntity;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
//import com.springboot.entity.ReactEntity.ReactType;
import com.springboot.entity.CommentReactionEntity.ReactionType;
import com.springboot.dto.CommentDTO;
import com.springboot.mapper.CommentMapper;
import com.springboot.repository.CommentReactionRepository;
import com.springboot.repository.CommentRepository;
import com.springboot.repository.UserRepository;
import com.springboot.repository.VideoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommentReactionRepository commentReactionRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public CommentDTO addComment(Integer videoId, Integer userId, String content, Integer parentCommentId) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment content cannot be empty");
        }

        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found"));
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        CommentEntity comment = new CommentEntity();
        comment.setCommentVideo(video);
        comment.setCommentUser(user);
        comment.setContents(content.trim());

        if (parentCommentId != null && parentCommentId > 0) {
            CommentEntity parent = commentRepository.findById(parentCommentId)
                    .orElse(null);
            comment.setParentComment(parent);
        }

        CommentEntity saved = commentRepository.save(comment);
        return commentMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<CommentDTO> getCommentsByVideoId(Integer videoId, Integer userId) {
        List<CommentEntity> comments = commentRepository.findByVideoId(videoId);
        for (CommentEntity comment : comments) {
            loadReactions(comment, userId);
            if (comment.getReplies() != null) {
                for (CommentEntity reply : comment.getReplies()) {
                    loadReactions(reply, userId);
                }
            }
        }
        return commentMapper.toDTOs(comments);
    }

    @Transactional(readOnly = true)
    public List<CommentDTO> getCommentsByVideoId(Integer videoId) {
        List<CommentEntity> comments = commentRepository.findByVideoId(videoId);
        return commentMapper.toDTOs(comments);
    }

    @Transactional(readOnly = true)
    public int getCommentCount(Integer videoId) {
        return commentRepository.countByVideoId(videoId);
    }

    public CommentDTO updateComment(Integer commentId, Integer userId, String newContent) {
        if (newContent == null || newContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment content cannot be empty");
        }
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (!comment.getCommentUser().getUserId().equals(userId)) {
            throw new SecurityException("User not authorized to edit this comment");
        }
        comment.setContents(newContent.trim());
        CommentEntity saved = commentRepository.save(comment);
        return commentMapper.toDTO(saved);
    }

    public boolean deleteComment(Integer commentId, Integer userId) {
        return commentRepository.deleteByUser(commentId, userId) > 0;
    }

    public boolean addCommentReaction(Integer userId, Integer commentId, String reactionType) {
        if (!reactionType.equals("Like") && !reactionType.equals("Dislike")) {
            throw new IllegalArgumentException("Invalid reaction type");
        }
        ReactionType type = ReactionType.valueOf(reactionType);

        return commentReactionRepository.findByUserUserIdAndCommentCommentId(userId, commentId)
                .map(reaction -> {
                    reaction.setType(type);
                    commentReactionRepository.save(reaction);
                    return true;
                })
                .orElseGet(() -> {
                    UserEntity user = userRepository.findById(userId)
                            .orElseThrow(() -> new IllegalArgumentException("User not found"));
                    CommentEntity comment = commentRepository.findById(commentId)
                            .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
                    CommentReactionEntity newReaction = new CommentReactionEntity();
                    newReaction.setUser(user);
                    newReaction.setComment(comment);
                    newReaction.setType(type);
                    commentReactionRepository.save(newReaction);
                    return true;
                });
    }

    public boolean removeCommentReaction(Integer userId, Integer commentId) {
        commentReactionRepository.deleteByUserAndComment(userId, commentId);
        return true;
    }

    @Transactional(readOnly = true)
    public List<CommentDTO> getReplies(Integer parentCommentId) {
        List<CommentEntity> replies = commentRepository.findByParentCommentId(parentCommentId);
        return commentMapper.toDTOs(replies);
    }

    private void loadReactions(CommentEntity comment, Integer userId) {
    	int likes = commentReactionRepository.countByCommentIdAndType(comment.getCommentId(), ReactionType.Like);
        int dislikes = commentReactionRepository.countByCommentIdAndType(comment.getCommentId(), ReactionType.Dislike);
        
        comment.setLikeCount(likes);
        comment.setDislikeCount(dislikes);

        if (userId != null) {
            commentReactionRepository.findUserReactionType(userId, comment.getCommentId())
                    .ifPresent(type -> comment.setUserReaction(type.name()));
        }
    }
}