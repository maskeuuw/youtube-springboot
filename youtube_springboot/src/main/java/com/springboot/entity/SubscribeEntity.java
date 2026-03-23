package com.springboot.entity;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "subscribe", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"subscribe_user_id", "subscribe_channel_id"}))
public class SubscribeEntity {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscribe_id")
    private Integer subscribeId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscribe_user_id")
    private UserEntity subscribeUser;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscribe_channel_id")
    private ChannelEntity subscribeChannel;
}
