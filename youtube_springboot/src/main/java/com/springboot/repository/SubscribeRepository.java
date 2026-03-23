package com.springboot.repository;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.entity.ChannelEntity;
import com.springboot.entity.SubscribeEntity;
import com.springboot.entity.UserEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscribeRepository extends JpaRepository<SubscribeEntity, Integer> {

    Optional<SubscribeEntity> findBySubscribeUserAndSubscribeChannel(UserEntity user, ChannelEntity channel);

    List<SubscribeEntity> findBySubscribeUser(UserEntity user);

    List<SubscribeEntity> findBySubscribeChannel(ChannelEntity channel);

    long countBySubscribeChannel(ChannelEntity channel);

    boolean existsBySubscribeUserAndSubscribeChannel(UserEntity user, ChannelEntity channel);

    @Modifying
    @Query("DELETE FROM SubscribeEntity s WHERE s.subscribeUser = :user AND s.subscribeChannel = :channel")
    void deleteByUserAndChannel(@Param("user") UserEntity user, @Param("channel") ChannelEntity channel);
}