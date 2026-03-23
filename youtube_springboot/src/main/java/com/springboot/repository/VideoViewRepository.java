package com.springboot.repository;
 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.VideoViewEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VideoViewRepository extends JpaRepository<VideoViewEntity, Integer> {

    boolean existsByVideoVideoIdAndUserUserIdAndViewValidatedTrueAndViewTimestampAfter(
            Integer videoId, Integer userId, LocalDateTime since);

    boolean existsByVideoVideoIdAndIpAddressAndViewValidatedTrueAndViewTimestampAfter(
            Integer videoId, String ipAddress, LocalDateTime since);

    @Query("SELECT vv FROM VideoViewEntity vv WHERE vv.video.videoId = :videoId " +
           "AND vv.viewValidated = false AND vv.user.userId = :userId AND vv.ipAddress = :ipAddress " +
           "ORDER BY vv.viewTimestamp DESC")
    Optional<VideoViewEntity> findLatestUnvalidatedView(@Param("videoId") Integer videoId,
                                                         @Param("userId") Integer userId,
                                                         @Param("ipAddress") String ipAddress);

    List<VideoViewEntity> findByVideoVideoId(Integer videoId);

    List<VideoViewEntity> findByUserUserId(Integer userId);

    @Modifying
    @Query("DELETE FROM VideoViewEntity vv WHERE vv.viewValidated = false AND vv.viewTimestamp < :cutoffTime")
    void deleteOldUnvalidatedViews(@Param("cutoffTime") LocalDateTime cutoffTime);
}