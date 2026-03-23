package com.springboot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.springboot.dto.ChannelDTO;
import com.springboot.entity.ChannelEntity;
import com.springboot.entity.SubscribeEntity;
import com.springboot.entity.UserEntity;
import com.springboot.mapper.ChannelMapper;
import com.springboot.repository.ChannelRepository;
import com.springboot.repository.SubscribeRepository;
import com.springboot.repository.UserRepository;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Transactional
public class ChannelService {

    private final ChannelRepository channelRepository;
    private final SubscribeRepository subscribeRepository;
    private final UserRepository userRepository;
    private final ChannelMapper channelMapper;

    public ChannelDTO createChannel(ChannelEntity channel, Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (channelRepository.existsByUser(user)) {
            throw new IllegalArgumentException("User already has a channel");
        }
        if (channelRepository.existsByUserAndChannelName(user, channel.getChannelName())) {
            throw new IllegalArgumentException("Channel name already exists for this user");
        }
        channel.setUser(user);
        channel.setSubscriberCount(0);
        ChannelEntity saved = channelRepository.save(channel);
        user.setChannel(saved);
        return channelMapper.toDTO(saved);
    }

    public ChannelDTO createChannelWithImage(ChannelEntity channel, Integer userId, MultipartFile imageFile) throws IOException {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (channelRepository.existsByUser(user)) {
            throw new IllegalArgumentException("User already has a channel");
        }
        if (channelRepository.existsByUserAndChannelName(user, channel.getChannelName())) {
            throw new IllegalArgumentException("Channel name already exists for this user");
        }
        channel.setUser(user);
        channel.setSubscriberCount(0);
        if (imageFile != null && !imageFile.isEmpty()) {
            channel.setChannelImg(imageFile.getBytes());
        }
        ChannelEntity saved = channelRepository.save(channel);
        return channelMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public ChannelDTO getChannelById(Integer channelId) {
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));
        return channelMapper.toDTO(channel);
    }

    @Transactional(readOnly = true)
    public ChannelDTO getChannelByUser(UserEntity user) {
        ChannelEntity channel = channelRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found for user"));
        return channelMapper.toDTO(channel);
    }

    public ChannelDTO updateChannel(ChannelEntity channel) {
        ChannelEntity existing = channelRepository.findById(channel.getChannelId())
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));
        existing.setChannelName(channel.getChannelName());
        existing.setChannelDesc(channel.getChannelDesc());
        ChannelEntity updated = channelRepository.save(existing);
        return channelMapper.toDTO(updated);
    }

    public ChannelDTO updateChannelWithImage(ChannelEntity channel, MultipartFile imageFile) throws IOException {
        ChannelEntity existing = channelRepository.findById(channel.getChannelId())
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));
        existing.setChannelName(channel.getChannelName());
        existing.setChannelDesc(channel.getChannelDesc());
        if (imageFile != null && !imageFile.isEmpty()) {
            existing.setChannelImg(imageFile.getBytes());
        }
        ChannelEntity updated = channelRepository.save(existing);
        return channelMapper.toDTO(updated);
    }

    public void deleteChannel(Integer channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new IllegalArgumentException("Channel not found");
        }
        channelRepository.deleteById(channelId);
    }

    @Transactional(readOnly = true)
    public boolean userHasChannel(Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return channelRepository.existsByUser(user);
    }

    @Transactional(readOnly = true)
    public boolean isUserSubscribed(Integer userId, Integer channelId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));
        return subscribeRepository.existsBySubscribeUserAndSubscribeChannel(user, channel);
    }

    public boolean subscribeToChannel(Integer userId, Integer channelId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        if (subscribeRepository.existsBySubscribeUserAndSubscribeChannel(user, channel)) {
            return false; // already subscribed
        }

        SubscribeEntity subscription = new SubscribeEntity();
        subscription.setSubscribeUser(user);
        subscription.setSubscribeChannel(channel);
        subscribeRepository.save(subscription);

        // Update subscriber count in channel
        int count = channelRepository.getSubscriberCount(channelId);
        channel.setSubscriberCount(count);
        channelRepository.save(channel);

        return true;
    }

    public boolean unsubscribeFromChannel(Integer userId, Integer channelId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        ChannelEntity channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        subscribeRepository.findBySubscribeUserAndSubscribeChannel(user, channel)
                .ifPresent(subscribeRepository::delete);

        // Update subscriber count
        int count = channelRepository.getSubscriberCount(channelId);
        channel.setSubscriberCount(count);
        channelRepository.save(channel);

        return true;
    }

    @Transactional(readOnly = true)
    public Integer getSubscriberCount(Integer channelId) {
        return channelRepository.getSubscriberCount(channelId);
    }

    @Transactional(readOnly = true)
    public ChannelDTO getChannelByUserId(Integer userId) {
        ChannelEntity channel = channelRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found for user"));
        return channelMapper.toDTO(channel);
    }
}