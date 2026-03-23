package com.springboot.repository;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.CommentEntity;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<CommentEntity, Integer> {

    @Query("SELECT DISTINCT c FROM CommentEntity c " +
           "LEFT JOIN FETCH c.commentUser " +
           "LEFT JOIN FETCH c.replies r " +
           "LEFT JOIN FETCH r.commentUser " +
           "WHERE c.commentVideo.videoId = :videoId AND c.parentComment IS NULL " +
           "ORDER BY c.commentCreatedAt DESC")
    List<CommentEntity> findByVideoId(@Param("videoId") Integer videoId);

    @Query("SELECT DISTINCT c FROM CommentEntity c " +
           "LEFT JOIN FETCH c.commentUser " +
           "WHERE c.parentComment.commentId = :parentId " +
           "ORDER BY c.commentCreatedAt ASC")
    List<CommentEntity> findByParentCommentId(@Param("parentId") Integer parentCommentId);

    @Modifying
    @Query("DELETE FROM CommentEntity c WHERE c.commentId = :commentId AND c.commentUser.userId = :userId")
    int deleteByUser(@Param("commentId") Integer commentId, @Param("userId") Integer userId);

    @Query("SELECT COUNT(c) FROM CommentEntity c WHERE c.commentVideo.videoId = :videoId")
    int countByVideoId(@Param("videoId") Integer videoId);
}