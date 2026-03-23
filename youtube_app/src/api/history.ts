import axiosInstance from './axiosInstance';
import type { VideoSummary } from '../types';

export const getHistory = () =>
    axiosInstance.get<VideoSummary[]>('/history');

export const addToHistory = (videoId: number) =>
    axiosInstance.post('/history/add', { videoId });

export const removeFromHistory = (videoId: number) =>
    axiosInstance.delete(`/history/${videoId}`);

export const clearHistory = () =>
    axiosInstance.delete('/history/clear');
