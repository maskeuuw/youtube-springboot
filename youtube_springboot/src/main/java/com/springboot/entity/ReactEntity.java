package com.springboot.entity;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "React", uniqueConstraints = @UniqueConstraint(columnNames = { "react_user_id", "react_video_id" }))
public class ReactEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "react_id")
	private Integer reactId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "react_user_id")
	private UserEntity reactUser;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "react_video_id")
	private VideoEntity reactVideo;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private ReactType type;
	
	public enum ReactType {
        Like, Dislike
    }
}
