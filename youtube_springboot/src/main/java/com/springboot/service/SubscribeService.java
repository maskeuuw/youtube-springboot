package com.springboot.service;
 
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.dto.ChannelDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.entity.SubscribeEntity;
import com.springboot.entity.UserEntity;
import com.springboot.entity.VideoEntity;
import com.springboot.mapper.ChannelMapper;
import com.springboot.repository.ChannelRepository;
import com.springboot.repository.SubscribeRepository;
import com.springboot.repository.UserRepository;
import com.springboot.repository.VideoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class SubscribeService {

    private final SubscribeRepository subscribeRepository;
    private final ChannelRepository channelRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    private final ChannelMapper channelMapper;

    public boolean subscribeToChannel(Integer channelId, Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (isSubscribed(channelId, userId)) {
            return true;
        }
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        SubscribeEntity subscription = new SubscribeEntity();
        subscription.setSubscribeUser(user);
        subscription.setSubscribeChannel(channel);
        subscribeRepository.save(subscription);

        updateSubscriberCount(channel);
        return true;
    }

    public boolean unsubscribeFromChannel(Integer channelId, Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        subscribeRepository.findBySubscribeUserAndSubscribeChannel(user, channel)
                .ifPresent(subscribeRepository::delete);

        updateSubscriberCount(channel);
        return true;
    }

    @Transactional(readOnly = true)
    public boolean isSubscribed(Integer channelId, Integer userId) {
        if (userId == null || channelId == null) return false;
        UserEntity user = userRepository.findById(userId).orElse(null);
        ChannelEntity channel = channelRepository.findById(channelId).orElse(null);
        return user != null && channel != null && subscribeRepository.existsBySubscribeUserAndSubscribeChannel(user, channel);
    }

    @Transactional(readOnly = true)
    public long getSubscriberCount(Integer channelId) {
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));
        return subscribeRepository.countBySubscribeChannel(channel);
    }

    @Transactional(readOnly = true)
    public List<ChannelDTO> getSubscribedChannels(Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<ChannelEntity> channels = subscribeRepository.findBySubscribeUser(user).stream()
                .map(SubscribeEntity::getSubscribeChannel)
                .collect(Collectors.toList());
        return channelMapper.toDTOs(channels);
    }

    public boolean toggleSubscription(Integer channelId, Integer userId) {
        if (isSubscribed(channelId, userId)) {
            return unsubscribeFromChannel(channelId, userId);
        } else {
            return subscribeToChannel(channelId, userId);
        }
    }

    @Transactional(readOnly = true)
    public List<ChannelDTO> getEnrichedSubscribedChannels(Integer userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<SubscribeEntity> subscriptions = subscribeRepository.findBySubscribeUser(user);
        List<ChannelEntity> enriched = new ArrayList<>();
        for (SubscribeEntity sub : subscriptions) {
            ChannelEntity channel = sub.getSubscribeChannel();
            List<VideoEntity> videos = videoRepository.findByChannelChannelIdOrderByVideoCreatedAtDesc(channel.getChannelId());
            channel.setVideoCount(videos.size());
            if (!videos.isEmpty()) {
                int limit = Math.min(3, videos.size());
                channel.setLatestVideos(new ArrayList<>(videos.subList(0, limit)));
            }
            enriched.add(channel);
        }
        return channelMapper.toDTOs(enriched);
    }

    private void updateSubscriberCount(ChannelEntity channel) {
        long count = subscribeRepository.countBySubscribeChannel(channel);
        channel.setSubscriberCount((int) count);
        channelRepository.save(channel);
    }
}