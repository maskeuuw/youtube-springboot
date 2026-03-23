import { useSearchParams, Link } from "react-router-dom";
import { useVideo } from "../hooks/useVideo";
import { useAuth } from "../contexts/AuthContext";
import { useEffect, useState, useRef } from "react";
import { getComments, recordView, addToHistory, getVideos } from "../api";
import { likeVideo, dislikeVideo, removeReaction } from "../api/videos";
import type { Comment, VideoSummary } from "../types";
import VideoPlayer from "../components/features/VideoPlayer";
import CommentSection from "../components/features/CommentSection";
import SaveToPlaylistModal from "../components/features/SaveToPlaylistModal";

export default function Watch() {
  const [searchParams] = useSearchParams();
  const videoId = Number(searchParams.get("v"));
  const { user } = useAuth();
  const { video, loading } = useVideo(videoId, user?.userId);

  // Guard against multiple view/history triggers
  const viewRecordedRef = useRef(false);

  const [comments, setComments] = useState<Comment[]>([]);
  const [commentCount, setCommentCount] = useState(0);
  const [relatedVideos, setRelatedVideos] = useState<VideoSummary[]>([]);
  const [showFullDesc, setShowFullDesc] = useState(false);

  // Local state for video like/dislike (optimistic updates)
  const [videoLiked, setVideoLiked] = useState(false);
  const [videoDisliked, setVideoDisliked] = useState(false);
  const [videoLikeCount, setVideoLikeCount] = useState(0);
  const [liking, setLiking] = useState(false); // prevent double clicks

  // Playlist state
  const [showSaveModal, setShowSaveModal] = useState(false);

  // Sync local state with video data when it loads or changes
  useEffect(() => {
    if (video) {
      setVideoLiked(video.liked);
      setVideoDisliked(video.disliked);
      setVideoLikeCount(video.likeCount);
      viewRecordedRef.current = false; // reset guard for new video
    }
  }, [video]);

  // Recursive comment update (handles replies)
  const handleCommentReaction = (updatedComment: Comment) => {
    const updateCommentInTree = (commentsList: Comment[]): Comment[] => {
      return commentsList.map((comment) => {
        if (comment.commentId === updatedComment.commentId) {
          return updatedComment;
        }
        if (comment.replies && comment.replies.length > 0) {
          return {
            ...comment,
            replies: updateCommentInTree(comment.replies),
          };
        }
        return comment;
      });
    };
    setComments((prevComments) => updateCommentInTree(prevComments));
  };

  const handleReplyAdded = (parentCommentId: number, reply: Comment) => {
    setComments((prevComments) =>
      prevComments.map((comment) =>
        comment.commentId === parentCommentId
          ? { ...comment, replies: [...(comment.replies || []), reply] }
          : comment,
      ),
    );
    setCommentCount((prev) => prev + 1);
  };

  // Like handler with optimistic update
  const handleLike = async () => {
    if (!user) return; // Optionally show login prompt
    if (liking) return;
    setLiking(true);

    const wasLiked = videoLiked;
    const wasDisliked = videoDisliked;
    const oldCount = videoLikeCount;

    // Optimistic update
    if (wasLiked) {
      setVideoLiked(false);
      setVideoLikeCount(oldCount - 1);
    } else {
      setVideoLiked(true);
      setVideoDisliked(false);
      setVideoLikeCount(oldCount + 1);
    }

    try {
      if (wasLiked) {
        await removeReaction(videoId);
      } else {
        await likeVideo(videoId);
      }
    } catch (error) {
      // Revert on error
      setVideoLiked(wasLiked);
      setVideoDisliked(wasDisliked);
      setVideoLikeCount(oldCount);
      console.error("Failed to like", error);
    } finally {
      setLiking(false);
    }
  };

  // Dislike handler with optimistic update
  const handleDislike = async () => {
    if (!user) return;
    if (liking) return;
    setLiking(true);

    const wasLiked = videoLiked;
    const wasDisliked = videoDisliked;
    const oldCount = videoLikeCount;

    // Optimistic update
    if (wasDisliked) {
      setVideoDisliked(false);
    } else {
      setVideoDisliked(true);
      setVideoLiked(false);
      if (wasLiked) {
        setVideoLikeCount(oldCount - 1);
      }
    }

    try {
      if (wasDisliked) {
        await removeReaction(videoId);
      } else {
        await dislikeVideo(videoId);
      }
    } catch (error) {
      // Revert
      setVideoLiked(wasLiked);
      setVideoDisliked(wasDisliked);
      setVideoLikeCount(oldCount);
      console.error("Failed to dislike", error);
    } finally {
      setLiking(false);
    }
  };

  // Fetch comments and related videos when videoId changes
  useEffect(() => {
    if (!videoId || isNaN(videoId)) return;

    getComments(videoId, user?.userId)
      .then((res) => {
        setComments(res.data.comments || []);
        setCommentCount(res.data.commentCount || 0);
      })
      .catch(() => {
        setComments([]);
        setCommentCount(0);
      });

    getVideos()
      .then((res) => {
        setRelatedVideos(
          (res.data || []).filter((v: VideoSummary) => v.videoId !== videoId),
        );
      })
      .catch(() => setRelatedVideos([]));
  }, [videoId, user]);

  // Track view and add to history based on video duration
  const handleTimeUpdate = (currentTime: number, duration: number) => {
    if (duration > 0 && !viewRecordedRef.current) {
      // Dynamic trigger: min 3s, max 10s, or 15% of duration
      const triggerTime = Math.min(10, Math.max(3, duration * 0.15));

      if (currentTime >= triggerTime) {
        viewRecordedRef.current = true;
        recordView(videoId, Math.floor(currentTime)).catch(console.error);
        addToHistory(videoId).catch(console.error);
      }
    }
  };

  // Validate videoId early
  if (isNaN(videoId)) {
    return (
      <div className="text-center py-20 text-zinc-500 text-xl font-medium">
        Invalid Video ID
      </div>
    );
  }

  if (loading) {
    return (
      <div className="flex flex-col lg:flex-row gap-6 animate-pulse">
        <div className="flex-1">
          <div className="aspect-video bg-zinc-800 rounded-2xl mb-4"></div>
          <div className="h-8 bg-zinc-800 rounded w-3/4 mb-4"></div>
          <div className="flex gap-4">
            <div className="w-12 h-12 rounded-full bg-zinc-800"></div>
            <div className="flex-1 h-12 bg-zinc-800 rounded"></div>
          </div>
        </div>
        <div className="w-full lg:w-[400px] flex flex-col gap-4">
          {[...Array(5)].map((_, i) => (
            <div key={i} className="flex gap-2">
              <div className="w-40 aspect-video bg-zinc-800 rounded-lg"></div>
              <div className="flex-1 space-y-2 py-1">
                <div className="h-4 bg-zinc-800 rounded w-full"></div>
                <div className="h-3 bg-zinc-800 rounded w-1/2"></div>
              </div>
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (!video) {
    return (
      <div className="text-center py-20 text-zinc-500 text-xl font-medium">
        Video not found
      </div>
    );
  }

  const channelIcon = video.channelImgBase64
    ? `data:image/jpeg;base64,${video.channelImgBase64}`
    : `https://ui-avatars.com/api/?name=${encodeURIComponent(video.channelName)}&background=random`;

  return (
    <div className="flex flex-col lg:flex-row gap-8 relative">
      {/* Primary Content */}
      <div className="flex-1 min-w-0">
        <div className="aspect-video bg-black rounded-2xl overflow-hidden shadow-2xl z-10 sticky top-14 lg:static border border-zinc-800/50">
          <VideoPlayer
            src={`${import.meta.env.VITE_API_URL}/videos/stream?videoId=${videoId}`}
            onTimeUpdate={handleTimeUpdate}
          />
        </div>

        <h1 className="text-xl md:text-2xl font-bold mt-5 line-clamp-2">
          {video.videoName}
        </h1>

        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 mt-4">
          <div className="flex items-center gap-3">
            <Link to={`/channel/${video.channelId}`} className="shrink-0">
              <img
                src={channelIcon}
                alt={video.channelName}
                className="w-10 h-10 md:w-12 md:h-12 rounded-full object-cover"
              />
            </Link>
            <div className="min-w-0 mr-4">
              <Link
                to={`/channel/${video.channelId}`}
                className="font-bold flex items-center gap-1 hover:text-blue-400 transition-colors"
              >
                {video.channelName}
                <svg
                  className="w-3 h-3 text-zinc-400"
                  fill="currentColor"
                  viewBox="0 0 20 20"
                >
                  <path d="M6.267 3.455a3.066 3.066 0 001.745-.723 3.066 3.066 0 013.976 0 3.066 3.066 0 001.745.723 3.066 3.066 0 012.812 2.812c.051.64.3 1.241.723 1.745a3.066 3.066 0 010 3.976 3.066 3.066 0 00-.723 1.745 3.066 3.066 0 01-2.812 2.812 3.066 3.066 0 00-1.745.723 3.066 3.066 0 01-3.976 0 3.066 3.066 0 00-1.745-.723 3.066 3.066 0 01-2.812-2.812 3.066 3.066 0 00-.723-1.745 3.066 3.066 0 010-3.976 3.066 3.066 0 00.723-1.745 3.066 3.066 0 012.812-2.812zm7.44 5.252a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" />
                </svg>
              </Link>
              <p className="text-xs text-zinc-400">1.2M subscribers</p>
            </div>
            <button className="bg-zinc-100 text-zinc-950 font-semibold px-4 py-2 rounded-full hover:bg-zinc-200 transition-colors text-sm ml-2">
              Subscribe
            </button>
          </div>

          <div className="flex items-center gap-2">
            <div className="flex bg-zinc-800 rounded-full">
              <button
                onClick={handleLike}
                disabled={liking}
                className={`flex items-center gap-2 px-4 py-2 hover:bg-zinc-700 transition-colors border-r border-zinc-700 ${videoLiked ? "text-blue-500" : "text-zinc-100"
                  } disabled:opacity-50`}
              >
                <svg
                  className="w-5 h-5"
                  fill={videoLiked ? "currentColor" : "none"}
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M14 10h4.704a1 1 0 00.958-1.287l-1.335-4.673a3 3 0 00-2.873-2.18l-5.46-.001a1 1 0 00-.996.904L8.14 7.5a4 4 0 01-3.14 3.5h0a1 1 0 00-.5.866v7.5a1 1 0 001 1h8.868a3 3 0 002.94-2.422l1.246-6.23a1 1 0 00-.986-1.127l-3.564-.001z"
                  />
                </svg>
                <span className="font-medium text-sm">{videoLikeCount}</span>
              </button>
              <button
                onClick={handleDislike}
                disabled={liking}
                className={`flex items-center px-4 py-2 hover:bg-zinc-700 transition-colors ${videoDisliked ? "text-blue-500" : "text-zinc-100"
                  } disabled:opacity-50`}
              >
                <svg
                  className="w-5 h-5 flex-shrink-0 rotate-180"
                  fill={videoDisliked ? "currentColor" : "none"}
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M14 10h4.704a1 1 0 00.958-1.287l-1.335-4.673a3 3 0 00-2.873-2.18l-5.46-.001a1 1 0 00-.996.904L8.14 7.5a4 4 0 01-3.14 3.5h0a1 1 0 00-.5.866v7.5a1 1 0 001 1h8.868a3 3 0 002.94-2.422l1.246-6.23a1 1 0 00-.986-1.127l-3.564-.001z"
                  />
                </svg>
              </button>
            </div>

            <button className="flex bg-zinc-800 items-center gap-2 px-4 py-2 rounded-full hover:bg-zinc-700 transition-colors">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" /></svg>
              <span className="font-medium text-sm">Share</span>
            </button>

            <button
              onClick={() => {
                if (user) setShowSaveModal(true);
                else alert("Please log in to save to playlists");
              }}
              className="flex bg-zinc-800 items-center gap-2 px-4 py-2 rounded-full hover:bg-zinc-700 transition-colors"
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v3m0 0v3m0-3h3m-3 0H9m12 0a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
              <span className="font-medium text-sm">Save</span>
            </button>

            <button className="p-2 bg-zinc-800 rounded-full hover:bg-zinc-700 transition-colors">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 12h.01M12 12h.01M19 12h.01M6 12a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0zm7 0a1 1 0 11-2 0 1 1 0 012 0z" /></svg>
            </button>
          </div>
        </div>

        {/* Description Box */}
        <div
          className="mt-5 p-4 bg-zinc-900 border border-zinc-800 rounded-xl hover:bg-zinc-800 transition-colors cursor-pointer group"
          onClick={() => setShowFullDesc(!showFullDesc)}
        >
          <div className="flex gap-3 text-sm font-semibold mb-1">
            <span>{video.formattedViews || `${video.viewCount.toLocaleString()} views`}</span>
            <span>{video.timeAgo || video.videoCreatedAt}</span>
            {video.categoryName && (
              <Link
                to={`/?category=${video.categoryId}`}
                className="text-blue-500 hover:text-blue-400"
                onClick={(e) => e.stopPropagation()} // prevent description toggle
              >
                #{video.categoryName.replace(/\s+/g, "")}
              </Link>
            )}
          </div>
          <p
            className={`text-sm leading-relaxed whitespace-pre-line ${showFullDesc ? "" : "line-clamp-3"
              }`}
          >
            {video.videoDesc || "No description provided."}
          </p>
          <button className="text-zinc-100 font-bold text-sm mt-3 hover:underline">
            {showFullDesc ? "Show less" : "...more"}
          </button>
        </div>

        {/* Comments */}
        <div className="mt-8">
          <CommentSection
            videoId={videoId}
            comments={comments}
            commentCount={commentCount}
            onCommentAdded={(newComment) => {
              setComments((prev) => [newComment, ...prev]);
              setCommentCount((prev) => prev + 1);
            }}
            onCommentReaction={handleCommentReaction}
            onReplyAdded={handleReplyAdded}
          />
        </div>
      </div>

      {/* Sidebar */}
      <div className="w-full lg:w-[400px] shrink-0">
        <h2 className="text-lg font-bold mb-4 px-1">Related Videos</h2>
        <div className="flex flex-col gap-4">
          {relatedVideos.map((v) => (
            <div
              key={v.videoId}
              className="flex gap-3 px-1 group cursor-pointer"
            >
              <Link
                to={`/watch?v=${v.videoId}`}
                className="w-40 h-24 shrink-0 overflow-hidden rounded-lg bg-zinc-800 relative"
              >
                <img
                  src={
                    v.videoThumbnailBase64
                      ? `data:image/jpeg;base64,${v.videoThumbnailBase64}`
                      : "https://images.unsplash.com/photo-1626814026160-2237a95fc5a0?q=80&w=1000&auto=format&fit=crop"
                  }
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                  alt={v.videoName}
                />
              </Link>
              <div className="flex flex-col min-w-0 py-0.5">
                <Link to={`/watch?v=${v.videoId}`}>
                  <h3 className="text-sm font-semibold line-clamp-2 leading-tight group-hover:text-blue-400 transition-colors">
                    {v.videoName}
                  </h3>
                </Link>
                <Link
                  to={`/channel/${v.channelId}`}
                  className="text-xs text-zinc-400 mt-1 hover:text-zinc-200 transition-colors truncate"
                >
                  {v.channelName}
                </Link>
                <div className="text-xs text-zinc-400 flex items-center gap-1 mt-0.5">
                  <span>{v.formattedViews || `${v.viewCount.toLocaleString()} views`}</span>
                  <span>•</span>
                  <span>{v.timeAgo || v.videoCreatedAt}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* SHARED SAVE TO PLAYLIST MODAL */}
      {showSaveModal && (
        <SaveToPlaylistModal
          videoId={videoId}
          onClose={() => setShowSaveModal(false)}
        />
      )}
    </div>
  );
}
