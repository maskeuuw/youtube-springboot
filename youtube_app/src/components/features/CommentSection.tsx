import { useState } from 'react';
import type { Comment } from '../../types';
import { useAuth } from '../../hooks/useAuth';
import { addComment, reactToComment, removeCommentReaction } from '../../api/comments';

interface CommentSectionProps {
  videoId: number;
  comments: Comment[];
  commentCount: number;
  onCommentAdded: (comment: Comment) => void;
  onCommentReaction: (updatedComment: Comment) => void;
  onReplyAdded: (parentCommentId: number, reply: Comment) => void;
}

export default function CommentSection({
  videoId,
  comments,
  commentCount,
  onCommentAdded,
  onCommentReaction,
  onReplyAdded
}: CommentSectionProps) {
  const { user } = useAuth();
  const [newComment, setNewComment] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [reactingCommentId, setReactingCommentId] = useState<number | null>(null);

  // Reply states
  const [replyContent, setReplyContent] = useState('');
  const [replyingToId, setReplyingToId] = useState<number | null>(null);
  const [submittingReply, setSubmittingReply] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !newComment.trim()) return;
    setSubmitting(true);
    try {
      const res = await addComment(videoId, newComment);
      onCommentAdded(res.data.comment);
      setNewComment('');
    } catch (error) {
      console.error('Failed to add comment', error);
    } finally {
      setSubmitting(false);
    }
  };

  const handleReplySubmit = async (parentCommentId: number) => {
    if (!user || !replyContent.trim()) return;
    setSubmittingReply(true);
    try {
      const res = await addComment(videoId, replyContent, parentCommentId);
      onReplyAdded(parentCommentId, res.data.comment);
      setReplyContent('');
      setReplyingToId(null);
    } catch (error) {
      console.error('Failed to add reply', error);
    } finally {
      setSubmittingReply(false);
    }
  };

  const handleReaction = async (comment: Comment, type: 'Like' | 'Dislike') => {
    if (!user) return;
    setReactingCommentId(comment.commentId);

    // Optimistically update the comment locally
    const optimisticComment = { ...comment };
    const wasSameReaction = comment.userReaction === type;
    if (wasSameReaction) {
      optimisticComment.userReaction = null;
      if (type === 'Like') optimisticComment.likeCount -= 1;
      else optimisticComment.dislikeCount -= 1;
    } else {
      if (comment.userReaction === 'Like') optimisticComment.likeCount -= 1;
      if (comment.userReaction === 'Dislike') optimisticComment.dislikeCount -= 1;
      optimisticComment.userReaction = type;
      if (type === 'Like') optimisticComment.likeCount += 1;
      else optimisticComment.dislikeCount += 1;
    }

    onCommentReaction(optimisticComment);

    try {
      if (wasSameReaction) {
        await removeCommentReaction(comment.commentId);
      } else {
        await reactToComment(comment.commentId, type);
      }
    } catch (error) {
      console.error('Failed to react', error);
      onCommentReaction(comment); // revert
    } finally {
      setReactingCommentId(null);
    }
  };

  // Recursive rendering of comments and replies
  const renderComment = (comment: Comment, isReply = false) => (
    <div key={comment.commentId} className={`${isReply ? 'ml-12 mt-2' : 'border-b border-zinc-800 pb-3'}`}>
      <div className="flex items-start gap-3">
        {comment.userChannelImgBase64 ? (
          <img
            src={`data:image/jpeg;base64,${comment.userChannelImgBase64}`}
            alt={comment.userName}
            className="w-10 h-10 rounded-full object-cover"
          />
        ) : (
          <div className="w-10 h-10 rounded-full bg-zinc-700 flex items-center justify-center text-sm font-bold">
            {comment.userName[0]}
          </div>
        )}
        <div className="flex-1">
          <div className="flex items-center gap-2">
            <span className="font-semibold">{comment.userName}</span>
            <span className="text-xs text-zinc-500">{comment.formattedDate}</span>
          </div>
          <p className="mt-1 text-zinc-200">{comment.contents}</p>
          <div className="flex items-center gap-4 mt-2">
            <button
              onClick={() => handleReaction(comment, 'Like')}
              disabled={reactingCommentId === comment.commentId}
              className={`flex items-center gap-2 px-3 py-1.5 rounded-full hover:bg-zinc-800 transition-colors ${
                comment.userReaction === 'Like'
                  ? 'text-blue-500 bg-blue-500/10'
                  : 'text-zinc-400'
              } disabled:opacity-50`}
            >
              <span className="text-lg">👍</span>
              <span className="text-xs font-bold">{comment.likeCount}</span>
            </button>
            <button
              onClick={() => handleReaction(comment, 'Dislike')}
              disabled={reactingCommentId === comment.commentId}
              className={`flex items-center gap-2 px-3 py-1.5 rounded-full hover:bg-zinc-800 transition-colors ${
                comment.userReaction === 'Dislike'
                  ? 'text-blue-500 bg-blue-500/10'
                  : 'text-zinc-400'
              } disabled:opacity-50`}
            >
              <span className="text-lg rotate-180 inline-block">👍</span>
              {comment.dislikeCount !== undefined && (
                <span className="text-xs font-bold">{comment.dislikeCount}</span>
              )}
            </button>
            <button
              onClick={() => setReplyingToId(comment.commentId)}
              className="text-xs text-zinc-400 hover:text-zinc-200 font-medium"
            >
              Reply
            </button>
          </div>

          {/* Reply form */}
          {replyingToId === comment.commentId && (
            <div className="mt-3">
              <textarea
                value={replyContent}
                onChange={(e) => setReplyContent(e.target.value)}
                placeholder={`Reply to ${comment.userName}...`}
                className="w-full p-2 border rounded-lg resize-none bg-zinc-800 border-zinc-700 text-zinc-100 text-sm"
                rows={2}
                autoFocus
              />
              <div className="flex gap-2 mt-2">
                <button
                  onClick={() => handleReplySubmit(comment.commentId)}
                  disabled={submittingReply || !replyContent.trim()}
                  className="px-3 py-1 bg-blue-600 text-white rounded-lg text-sm disabled:opacity-50"
                >
                  {submittingReply ? 'Posting...' : 'Post Reply'}
                </button>
                <button
                  onClick={() => {
                    setReplyingToId(null);
                    setReplyContent('');
                  }}
                  className="px-3 py-1 bg-zinc-700 text-zinc-200 rounded-lg text-sm"
                >
                  Cancel
                </button>
              </div>
            </div>
          )}

          {/* Render replies recursively */}
          {comment.replies && comment.replies.length > 0 && (
            <div className="mt-2 space-y-2">
              {comment.replies.map(reply => renderComment(reply, true))}
            </div>
          )}
        </div>
      </div>
    </div>
  );

  return (
    <div className="mt-6">
      <h3 className="text-xl font-semibold mb-6">
        {commentCount.toLocaleString()} {commentCount === 1 ? 'Comment' : 'Comments'}
      </h3>

      {user ? (
        <form onSubmit={handleSubmit} className="mb-6">
          <textarea
            value={newComment}
            onChange={(e) => setNewComment(e.target.value)}
            placeholder="Add a comment..."
            className="w-full p-2 border rounded-lg resize-none bg-zinc-800 border-zinc-700 text-zinc-100"
            rows={3}
          />
          <button
            type="submit"
            disabled={submitting || !newComment.trim()}
            className="mt-2 px-4 py-2 bg-blue-600 text-white rounded-lg disabled:opacity-50"
          >
            {submitting ? 'Posting...' : 'Comment'}
          </button>
        </form>
      ) : (
        <p className="mb-4 text-zinc-400">
          Please <a href="/login" className="text-blue-400 hover:underline">log in</a> to comment.
        </p>
      )}

      <div className="space-y-4">
        {comments.map(comment => renderComment(comment))}
      </div>
    </div>
  );
}