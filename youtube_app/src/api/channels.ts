import axiosInstance from './axiosInstance';
import type { Channel, VideoSummary } from '../types';

export const getChannel = (channelId: number, userId?: number) =>
  axiosInstance.get<Channel>(`/channels/${channelId}`, {
    params: { userId },
  });

export const getChannelVideos = (channelId: number) =>
  axiosInstance.get<VideoSummary[]>(`/channels/${channelId}/videos`);

export const subscribe = (channelId: number) =>
  axiosInstance.post(`/channels/${channelId}/subscribe`);

export const unsubscribe = (channelId: number) =>
  axiosInstance.post(`/channels/${channelId}/unsubscribe`);

export const createChannel = (
  channelName: string,
  channelDesc: string,
  channelImage?: File
) => {
  const formData = new FormData();
  formData.append('channelName', channelName);
  if (channelDesc) formData.append('channelDesc', channelDesc);
  if (channelImage) formData.append('channelImage', channelImage);

  return axiosInstance.post<{
    success: boolean;
    message: string;
    channel: Channel;
  }>('/channels', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};

export const updateChannel = (
  channelId: number,
  channelName?: string,
  channelDesc?: string,
  channelImage?: File
) => {
  const formData = new FormData();
  if (channelName) formData.append('channelName', channelName);
  if (channelDesc) formData.append('channelDesc', channelDesc);
  if (channelImage) formData.append('channelImage', channelImage);

  return axiosInstance.put<{
    success: boolean;
    message: string;
    channel: Channel;
  }>(`/channels/${channelId}`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};