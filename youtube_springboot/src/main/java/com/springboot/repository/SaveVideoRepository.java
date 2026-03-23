package com.springboot.repository;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.SaveVideoEntity;
import com.springboot.entity.VideoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaveVideoRepository extends JpaRepository<SaveVideoEntity, Integer> {

    List<SaveVideoEntity> findByUserUserIdOrderBySavedAtDesc(Integer userId);

    @Query("SELECT sv.video FROM SaveVideoEntity sv WHERE sv.user.userId = :userId ORDER BY sv.savedAt DESC")
    List<VideoEntity> findSavedVideosByUserId(@Param("userId") Integer userId);

    boolean existsByUserUserIdAndVideoVideoId(Integer userId, Integer videoId);

    Optional<SaveVideoEntity> findByUserUserIdAndVideoVideoId(Integer userId, Integer videoId);

    @Modifying
    @Query("DELETE FROM SaveVideoEntity sv WHERE sv.user.userId = :userId AND sv.video.videoId = :videoId")
    int deleteByUserIdAndVideoId(@Param("userId") Integer userId, @Param("videoId") Integer videoId);

    int countByUserUserId(Integer userId);

    @Modifying
    @Query("DELETE FROM SaveVideoEntity sv WHERE sv.user.userId = :userId")
    void deleteAllByUserId(@Param("userId") Integer userId);
}