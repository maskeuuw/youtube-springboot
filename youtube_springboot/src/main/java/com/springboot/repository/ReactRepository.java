package com.springboot.repository;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.ReactEntity;
import com.springboot.entity.ReactEntity.ReactType;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReactRepository extends JpaRepository<ReactEntity, Integer> {

    Optional<ReactEntity> findByReactUserAndReactVideo(UserEntity user, VideoEntity video);

    List<ReactEntity> findByReactVideo(VideoEntity video);

    List<ReactEntity> findByReactUser(UserEntity user);

    long countByReactVideoAndType(VideoEntity video, ReactType type);

    boolean existsByReactUserAndReactVideo(UserEntity user, VideoEntity video);

    boolean existsByReactUserAndReactVideoAndType(UserEntity user, VideoEntity video, ReactType type);

    @Modifying
    @Query("DELETE FROM ReactEntity r WHERE r.reactUser = :user AND r.reactVideo = :video")
    void deleteByUserAndVideo(@Param("user") UserEntity user, @Param("video") VideoEntity video);

    @Modifying
    @Query("DELETE FROM ReactEntity r WHERE r.reactVideo = :video")
    void deleteByVideo(@Param("video") VideoEntity video);

    @Modifying
    @Query("DELETE FROM ReactEntity r WHERE r.reactUser = :user")
    void deleteByUser(@Param("user") UserEntity user);
}