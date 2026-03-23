import axiosInstance from './axiosInstance';
import type { Video, VideoSummary } from '../types';

// export const getVideos = (search?: string, category?: string) =>
//   axiosInstance.get<VideoSummary[]>('/videos', {
//     params: { search, category },
//   });

export const getVideos = (search?: string, categoryId?: number) =>
  axiosInstance.get<VideoSummary[]>('/videos', {
    params: { search, categoryId },  // backend expects categoryId
  });

export const getVideo = (videoId: number, userId?: number) =>
  axiosInstance.get<Video>(`/videos/${videoId}`, {
    params: { userId },
  });

export const getRecommendations = (videoId: number, channelId: number, userId?: number) =>
  axiosInstance.get<VideoSummary[]>(`/videos/${videoId}/recommendations`, {
    params: { channelId, userId },
  });

export const recordView = (videoId: number, watchSeconds: number) =>
  axiosInstance.post(`/videos/${videoId}/view`, { watchSeconds });

export const addToHistory = (videoId: number) =>
  axiosInstance.post(`/videos/${videoId}/history`);

export const likeVideo = (videoId: number) =>
  axiosInstance.post(`/videos/${videoId}/like`);

export const dislikeVideo = (videoId: number) =>
  axiosInstance.post(`/videos/${videoId}/dislike`);

export const removeReaction = (videoId: number) =>
  axiosInstance.delete(`/videos/${videoId}/reaction`);

// export const uploadVideo = (
//   videoFile: File,
//   videoName: string,
//   videoDesc: string,
//   visibility: string,
//   category?: string,
//   thumbnail?: File,
//   onProgress?: (percentage: number) => void
// ) => {
//   const formData = new FormData();
//   formData.append('videoFile', videoFile);
//   formData.append('videoName', videoName);
//   if (videoDesc) formData.append('videoDesc', videoDesc);
//   formData.append('videoVisibility', visibility);
//   if (category) formData.append('videoCategory', category);
//   if (thumbnail) formData.append('thumbnail', thumbnail);

//   return axiosInstance.post<{ success: boolean; message: string }>(
//     '/videos/upload',
//     formData,
//     {
//       headers: { 'Content-Type': 'multipart/form-data' },
//       onUploadProgress: (progressEvent) => {
//         if (onProgress && progressEvent.total) {
//           const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total);
//           onProgress(percentCompleted);
//         }
//       },
//     }
//   );
// };

export const uploadVideo = (
  videoFile: File,
  videoName: string,
  videoDesc: string,
  visibility: string,
  categoryId?: number,                // changed from category?: string
  thumbnail?: File,
  onProgress?: (percentage: number) => void
) => {
  const formData = new FormData();
  formData.append('videoFile', videoFile);
  formData.append('videoName', videoName);
  if (videoDesc) formData.append('videoDesc', videoDesc);
  formData.append('videoVisibility', visibility);
  if (categoryId) formData.append('categoryId', String(categoryId)); // append as integer
  if (thumbnail) formData.append('thumbnail', thumbnail);

  return axiosInstance.post<{ success: boolean; message: string }>(
    '/videos/upload',
    formData,
    {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: (progressEvent) => {
        if (onProgress && progressEvent.total) {
          const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total);
          onProgress(percentCompleted);
        }
      },
    }
  );
};