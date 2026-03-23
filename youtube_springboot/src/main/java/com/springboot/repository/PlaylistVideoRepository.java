package com.springboot.repository;

import com.springboot.entity.PlaylistVideoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistVideoRepository extends JpaRepository<PlaylistVideoEntity, Integer> {
    List<PlaylistVideoEntity> findByPlaylistPlaylistIdOrderByPositionAsc(Integer playlistId);

    void deleteByPlaylistPlaylistIdAndVideoVideoId(Integer playlistId, Integer videoId);
}
