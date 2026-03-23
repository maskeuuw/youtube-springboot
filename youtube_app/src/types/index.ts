export interface User {
  userId: number;
  userName: string;
  userEmail: string;
  userRole: string;
  userStatus: string;
  channelId?: number;
}

export interface Channel {
  channelId: number;
  channelName: string;
  channelDesc?: string;
  channelImgBase64?: string;
  subscriberCount: number;
  videoCount: number;
  verified: boolean;
  latestVideos?: VideoSummary[];
  subscribed?: boolean; // Added to track current user's sub status
}

export interface VideoSummary {
  videoId: number;
  videoName: string;
  videoThumbnailBase64?: string;
  viewCount: number;
  videoCreatedAt: string;
  watchedAt?: string; // Found in Java DTO, useful for History page
  channelId: number;
  channelName: string;
  channelImgBase64?: string;
  formattedViews?: string;
  timeAgo?: string;
  categoryId?: number;
  categoryName?: string;
}

export interface Video extends VideoSummary {
  videoDesc?: string;
  videoUrl: string;
  videoVisibility: string;
  liked: boolean;
  disliked: boolean;
  saved: boolean;
  subscribed: boolean; // Vital for the Watch page "Subscribe" button
  likeCount: number;
  dislikeCount: number;
  comments?: Comment[];
}

export interface Comment {
  commentId: number;
  contents: string;
  commentCreatedAt: string;
  userId: number;
  userName: string;
  userChannelImgBase64?: string;
  // Strictly typed to match your Java strings "Like" / "Dislike"
  userReaction?: 'Like' | 'Dislike' | null;
  likeCount: number;
  dislikeCount: number;
  replies?: Comment[];
  formattedDate?: string;
}

export interface Playlist {
  playlistId: number;
  channelId: number;
  channelName: string;
  playlistName: string;
  playlistDesc?: string;
  playlistVisibility: string;
  createdAt: string;
  timeAgo?: string;
  videoCount: number;
  firstVideoThumbnailBase64?: string;
  videos?: VideoSummary[];
}