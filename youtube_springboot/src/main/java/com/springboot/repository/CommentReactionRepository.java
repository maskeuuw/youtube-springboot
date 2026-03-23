package com.springboot.repository;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.CommentReactionEntity;
//import com.springboot.entity.ReactEntity.ReactType;
import com.springboot.entity.CommentReactionEntity.ReactionType;
import java.util.Optional;

@Repository
public interface CommentReactionRepository extends JpaRepository<CommentReactionEntity, Integer> {

    Optional<CommentReactionEntity> findByUserUserIdAndCommentCommentId(Integer userId, Integer commentId);

    @Query("SELECT COUNT(cr) FROM CommentReactionEntity cr WHERE cr.comment.commentId = :commentId AND cr.type = :type")
    int countByCommentIdAndType(@Param("commentId") Integer commentId, @Param("type") ReactionType type);

    @Query("SELECT cr.type FROM CommentReactionEntity cr WHERE cr.user.userId = :userId AND cr.comment.commentId = :commentId")
    Optional<ReactionType> findUserReactionType(@Param("userId") Integer userId, @Param("commentId") Integer commentId);

    @Modifying
    @Query("DELETE FROM CommentReactionEntity cr WHERE cr.user.userId = :userId AND cr.comment.commentId = :commentId")
    void deleteByUserAndComment(@Param("userId") Integer userId, @Param("commentId") Integer commentId);
}