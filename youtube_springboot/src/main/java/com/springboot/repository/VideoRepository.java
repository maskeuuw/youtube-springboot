package com.springboot.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.ReactEntity.ReactType;
import com.springboot.entity.VideoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface VideoRepository extends JpaRepository<VideoEntity, Integer> {

	List<VideoEntity> findByVideoVisibilityOrderByVideoCreatedAtDesc(VideoEntity.VideoVisibility visibility);

	List<VideoEntity> findByChannelChannelIdOrderByVideoCreatedAtDesc(Integer channelId);

	List<VideoEntity> findByChannelChannelIdAndVideoVisibilityOrderByVideoCreatedAtDesc(Integer channelId,
			VideoEntity.VideoVisibility visibility);

	List<VideoEntity> findByCategoryCategoryIdAndVideoVisibilityOrderByVideoCreatedAtDesc(Integer categoryId,
			VideoEntity.VideoVisibility visibility);

	List<VideoEntity> findByCategoryCategoryNameAndVideoVisibilityOrderByVideoCreatedAtDesc(String categoryName,
			VideoEntity.VideoVisibility visibility);

	@Query("SELECT v FROM VideoEntity v WHERE LOWER(v.videoName) LIKE LOWER(:query) OR LOWER(v.videoDesc) LIKE LOWER(:query)")
	List<VideoEntity> searchVideos(@Param("query") String query);

	@Modifying
	@Query("UPDATE VideoEntity v SET v.viewCount = COALESCE(v.viewCount, 0) + 1 WHERE v.videoId = :videoId")
	void incrementViewCount(@Param("videoId") Integer videoId);

	@Query("SELECT COUNT(v) FROM VideoEntity v WHERE v.channel.channelId = :channelId AND v.videoVisibility = :visibility")
	int countByChannelIdAndVisibility(@Param("channelId") Integer channelId,
			@Param("visibility") VideoEntity.VideoVisibility visibility);

	@Query("SELECT SUM(v.viewCount) FROM VideoEntity v WHERE v.channel.channelId = :channelId AND v.videoVisibility = :visibility")
	Long sumViewsByChannelIdAndVisibility(@Param("channelId") Integer channelId,
			@Param("visibility") VideoEntity.VideoVisibility visibility);

	@Query("SELECT COUNT(r) FROM ReactEntity r WHERE r.reactVideo.videoId = :videoId AND r.type = :type")
	int countReactionsByVideoIdAndType(@Param("videoId") Integer videoId, @Param("type") ReactType type);

	@Query("SELECT r.type FROM ReactEntity r WHERE r.reactUser.userId = :userId AND r.reactVideo.videoId = :videoId")
	Optional<ReactType> findUserReactionType(@Param("userId") Integer userId, @Param("videoId") Integer videoId);

	@Query("SELECT v FROM VideoEntity v JOIN FETCH v.channel "
			+ "WHERE v.videoId != :currentId AND v.videoVisibility = 'public_visibility' "
			+ "ORDER BY CASE WHEN v.channel.channelId = :channelId THEN 1 ELSE 2 END, v.viewCount DESC")
	List<VideoEntity> findSidebarRecommendations(@Param("currentId") Integer currentVideoId,
			@Param("channelId") Integer channelId, Pageable pageable);

	@Query("SELECT v FROM VideoEntity v JOIN FETCH v.channel WHERE "
			+ "(LOWER(v.videoName) LIKE LOWER(:query) OR LOWER(v.videoDesc) LIKE LOWER(:query)) "
			+ "AND v.videoVisibility = 'public_visibility' " + "ORDER BY v.viewCount DESC")
	Page<VideoEntity> searchVideos(@Param("query") String query, Pageable pageable);

	@Query("SELECT v.videoId FROM VideoEntity v WHERE "
			+ "(LOWER(v.videoName) LIKE LOWER(:query) OR LOWER(v.videoDesc) LIKE LOWER(:query)) "
			+ "AND v.videoVisibility = 'public_visibility' " + "ORDER BY v.viewCount DESC")
	List<Integer> searchVideoIds(@Param("query") String query, Pageable pageable);

	// 1. For video name suggestions (autocomplete)
	@Query("SELECT DISTINCT v.videoName FROM VideoEntity v WHERE LOWER(v.videoName) LIKE LOWER(:prefix) AND v.videoVisibility = 'public_visibility' ORDER BY v.viewCount DESC")
	List<String> findVideoNameSuggestions(@Param("prefix") String prefix, Pageable pageable);

	// 2. For trending searches (most viewed video names)
	@Query("SELECT v.videoName FROM VideoEntity v WHERE v.videoVisibility = 'public_visibility' ORDER BY v.viewCount DESC")
	List<String> findTrendingVideoNames(Pageable pageable);

	// 3. For counting search results
	@Query("SELECT COUNT(v) FROM VideoEntity v WHERE (LOWER(v.videoName) LIKE LOWER(:query) OR LOWER(v.videoDesc) LIKE LOWER(:query)) AND v.videoVisibility = 'public_visibility'")
	long countSearchResults(@Param("query") String query);
}