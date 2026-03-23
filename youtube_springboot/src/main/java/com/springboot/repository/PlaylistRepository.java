package com.springboot.repository;

import com.springboot.entity.PlaylistEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<PlaylistEntity, Integer> {
    List<PlaylistEntity> findByChannelChannelIdOrderByCreatedAtDesc(Integer channelId);

    List<PlaylistEntity> findByChannelChannelIdAndPlaylistVisibilityOrderByCreatedAtDesc(Integer channelId,
            PlaylistEntity.PlaylistVisibility visibility);
}
