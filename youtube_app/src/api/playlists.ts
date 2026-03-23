import axiosInstance from './axiosInstance';
import type { Playlist } from '../types';

export const createPlaylist = (name: string, desc?: string, visibility?: string) => {
    const formData = new FormData();
    formData.append('name', name);
    if (desc) formData.append('desc', desc);
    if (visibility) formData.append('visibility', visibility);
    return axiosInstance.post<{ success: boolean; message: string; playlist: Playlist }>('/playlists', formData);
};

export const getChannelPlaylists = (channelId: number) => {
    return axiosInstance.get<Playlist[]>(`/playlists/channel/${channelId}`);
};

export const getPlaylistDetails = (playlistId: number) => {
    return axiosInstance.get<Playlist>(`/playlists/${playlistId}`);
};

export const addVideoToPlaylist = (playlistId: number, videoId: number) => {
    return axiosInstance.post<{ success: boolean; message: string }>(`/playlists/${playlistId}/videos/${videoId}`);
};

export const removeVideoFromPlaylist = (playlistId: number, videoId: number) => {
    return axiosInstance.delete<{ success: boolean; message: string }>(`/playlists/${playlistId}/videos/${videoId}`);
};
