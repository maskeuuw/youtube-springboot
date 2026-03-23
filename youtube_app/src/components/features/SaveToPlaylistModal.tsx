import { useState, useEffect } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { getChannelPlaylists, addVideoToPlaylist, removeVideoFromPlaylist, createPlaylist, getPlaylistDetails } from '../../api/playlists';
import type { Playlist } from '../../types';

interface SaveToPlaylistModalProps {
    videoId: number;
    onClose: () => void;
}

export default function SaveToPlaylistModal({ videoId, onClose }: SaveToPlaylistModalProps) {
    const { user } = useAuth();
    const [userPlaylists, setUserPlaylists] = useState<Playlist[]>([]);
    const [loading, setLoading] = useState(true);
    const [showNewInput, setShowNewInput] = useState(false);
    const [newName, setNewName] = useState('');

    useEffect(() => {
        if (!user?.channelId) return;

        const fetchPlaylists = async () => {
            setLoading(true);
            try {
                const res = await getChannelPlaylists(user.channelId!);
                const detailedPlaylists = await Promise.all(
                    res.data.map(async (p) => {
                        const detailRes = await getPlaylistDetails(p.playlistId);
                        return detailRes.data;
                    })
                );
                setUserPlaylists(detailedPlaylists);
            } catch (err) {
                console.error("Failed to load playlists", err);
            } finally {
                setLoading(false);
            }
        };

        fetchPlaylists();
    }, [user?.channelId]);

    const togglePlaylist = async (playlist: Playlist) => {
        const isInPlaylist = playlist.videos?.some(v => v.videoId === videoId);
        try {
            if (isInPlaylist) {
                await removeVideoFromPlaylist(playlist.playlistId, videoId);
            } else {
                await addVideoToPlaylist(playlist.playlistId, videoId);
            }
            const updated = await getPlaylistDetails(playlist.playlistId);
            setUserPlaylists(prev => prev.map(p => p.playlistId === playlist.playlistId ? updated.data : p));
        } catch (err: any) {
            alert(err.message || "Action failed");
        }
    };

    const handleCreate = async () => {
        if (!newName.trim()) return;
        try {
            const res = await createPlaylist(newName);
            const newP = res.data.playlist;
            await addVideoToPlaylist(newP.playlistId, videoId);
            const updated = await getPlaylistDetails(newP.playlistId);
            setUserPlaylists(prev => [...prev, updated.data]);
            setNewName("");
            setShowNewInput(false);
        } catch (err: any) {
            alert(err.message || "Failed to create playlist");
        }
    };

    return (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm animate-in fade-in" onClick={onClose}>
            <div className="bg-zinc-900 w-full max-w-[300px] rounded-2xl border border-zinc-800 shadow-2xl overflow-hidden animate-in zoom-in-95 duration-200" onClick={e => e.stopPropagation()}>
                <div className="p-4 border-b border-zinc-800 flex justify-between items-center">
                    <h2 className="font-bold text-zinc-100">Save to...</h2>
                    <button onClick={onClose} className="text-zinc-400 hover:text-white transition-colors">
                        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" /></svg>
                    </button>
                </div>

                <div className="max-h-[300px] overflow-y-auto p-2 scrollbar-thin scrollbar-thumb-zinc-800">
                    {loading ? (
                        <div className="py-8 text-center text-zinc-500 text-sm animate-pulse italic">Loading playlists...</div>
                    ) : userPlaylists.length === 0 ? (
                        <div className="py-8 text-center text-zinc-500 text-sm px-4">No playlists yet. Create one below!</div>
                    ) : (
                        userPlaylists.map(playlist => {
                            const isChecked = playlist.videos?.some(v => v.videoId === videoId);
                            return (
                                <div
                                    key={playlist.playlistId}
                                    onClick={() => togglePlaylist(playlist)}
                                    className="flex items-center gap-3 p-3 rounded-xl hover:bg-zinc-800 cursor-pointer transition-colors group"
                                >
                                    <div className={`w-5 h-5 border-2 rounded transition-all flex items-center justify-center ${isChecked ? 'bg-blue-500 border-blue-500' : 'border-zinc-600 group-hover:border-zinc-400'}`}>
                                        {isChecked && (
                                            <svg className="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={3} d="M5 13l4 4L19 7" /></svg>
                                        )}
                                    </div>
                                    <span className="text-sm font-medium text-zinc-200 truncate flex-1">{playlist.playlistName}</span>
                                    {playlist.playlistVisibility === 'private_visibility' && (
                                        <svg className="w-3.5 h-3.5 text-zinc-500 shrink-0" fill="currentColor" viewBox="0 0 20 20"><path fillRule="evenodd" d="M5 9V7a5 5 0 0110 0v2a2 2 0 012 2v5a2 2 0 01-2 2H5a2 2 0 01-2-2v-5a2 2 0 012-2zm8-2v2H7V7a3 3 0 016 0z" clipRule="evenodd" /></svg>
                                    )}
                                </div>
                            );
                        })
                    )}
                </div>

                <div className="p-2 border-t border-zinc-800 bg-zinc-900/50">
                    {!showNewInput ? (
                        <button
                            onClick={() => setShowNewInput(true)}
                            className="w-full flex items-center gap-2 p-3 text-sm font-bold text-zinc-400 hover:text-white transition-colors"
                        >
                            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>
                            Create new playlist
                        </button>
                    ) : (
                        <div className="p-2 space-y-3 animate-in slide-in-from-top-2 duration-200">
                            <input
                                type="text"
                                value={newName}
                                onChange={(e) => setNewName(e.target.value)}
                                placeholder="Enter playlist name..."
                                className="w-full bg-zinc-950 border border-zinc-800 rounded-lg px-3 py-2 text-xs text-zinc-100 focus:outline-none focus:border-blue-500 transition-colors shadow-inner"
                                autoFocus
                                onKeyDown={(e) => e.key === 'Enter' && handleCreate()}
                            />
                            <div className="flex gap-2">
                                <button
                                    onClick={() => setShowNewInput(false)}
                                    className="flex-1 text-[10px] font-bold text-zinc-500 hover:text-zinc-300 py-1.5 transition-colors"
                                >
                                    Cancel
                                </button>
                                <button
                                    onClick={handleCreate}
                                    disabled={!newName.trim()}
                                    className="flex-1 bg-white text-black text-[10px] font-black rounded-full py-1.5 disabled:opacity-50 hover:bg-zinc-200 transition-all active:scale-95"
                                >
                                    Create
                                </button>
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}
