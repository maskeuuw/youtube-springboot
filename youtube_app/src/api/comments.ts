import axiosInstance from './axiosInstance';
import type { Comment } from '../types';

export const getComments = (videoId: number, userId?: number) =>
  axiosInstance.get<{ comments: Comment[]; commentCount: number }>(
    `/comments/video/${videoId}`,
    { params: { userId } }
  );

export const addComment = (videoId: number, content: string, parentCommentId?: number) =>
  axiosInstance.post('/comments', { videoId, content, parentCommentId });

export const updateComment = (commentId: number, content: string) =>
  axiosInstance.put(`/comments/${commentId}`, { content });

export const deleteComment = (commentId: number) =>
  axiosInstance.delete(`/comments/${commentId}`);

export const reactToComment = (commentId: number, reactionType: 'Like' | 'Dislike') =>
  axiosInstance.post(`/comments/${commentId}/react`, { reactionType });

export const removeCommentReaction = (commentId: number) =>
  axiosInstance.delete(`/comments/${commentId}/react`);