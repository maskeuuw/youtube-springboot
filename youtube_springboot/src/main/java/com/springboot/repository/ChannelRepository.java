package com.springboot.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.ChannelEntity;
import com.springboot.entity.UserEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChannelRepository extends JpaRepository<ChannelEntity, Integer> {

    Optional<ChannelEntity> findByUser(UserEntity user);

    boolean existsByUser(UserEntity user);

    boolean existsByUserAndChannelName(UserEntity user, String channelName);

    @Query("SELECT COUNT(s) FROM SubscribeEntity s WHERE s.subscribeChannel.channelId = :channelId")
    int getSubscriberCount(@Param("channelId") Integer channelId);

    @Query("SELECT c FROM ChannelEntity c LEFT JOIN FETCH c.user WHERE c.channelId = :channelId")
    Optional<ChannelEntity> findByIdWithImage(@Param("channelId") Integer channelId);

    @Query("SELECT c FROM ChannelEntity c WHERE c.user.userId = :userId")
    Optional<ChannelEntity> findByUserId(@Param("userId") Integer userId);
    
    @Query("SELECT c FROM ChannelEntity c JOIN FETCH c.user WHERE LOWER(c.channelName) LIKE LOWER(:query) " +
    	       "ORDER BY c.subscriberCount DESC")
    	Page<ChannelEntity> searchChannels(@Param("query") String query, Pageable pageable);
    
 // 1. For channel name suggestions (autocomplete)
    @Query("SELECT DISTINCT c.channelName FROM ChannelEntity c WHERE LOWER(c.channelName) LIKE LOWER(:prefix)")
    List<String> findChannelNameSuggestions(@Param("prefix") String prefix, Pageable pageable);

    // 2. For counting channel search results
    @Query("SELECT COUNT(c) FROM ChannelEntity c WHERE LOWER(c.channelName) LIKE LOWER(:query)")
    long countSearchResults(@Param("query") String query);
}