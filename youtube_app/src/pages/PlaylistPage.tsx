import { useParams, Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { getPlaylistDetails } from '../api/playlists';
import type { Playlist, VideoSummary } from '../types';

export default function PlaylistPage() {
    const { playlistId } = useParams<{ playlistId: string }>();
    const [playlist, setPlaylist] = useState<Playlist | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        if (!playlistId) return;
        setLoading(true);
        getPlaylistDetails(parseInt(playlistId))
            .then(res => setPlaylist(res.data))
            .catch(err => setError(err.message || 'Failed to load playlist'))
            .finally(() => setLoading(false));
    }, [playlistId]);

    if (loading) {
        return (
            <div className="flex flex-col lg:flex-row gap-8 animate-pulse">
                <div className="w-full lg:w-96 space-y-4">
                    <div className="aspect-video bg-zinc-800 rounded-2xl"></div>
                    <div className="h-8 bg-zinc-800 rounded w-3/4"></div>
                    <div className="h-4 bg-zinc-800 rounded w-1/2"></div>
                </div>
                <div className="flex-1 space-y-4">
                    {[...Array(5)].map((_, i) => (
                        <div key={i} className="h-20 bg-zinc-800 rounded-xl"></div>
                    ))}
                </div>
            </div>
        );
    }

    if (error || !playlist) {
        return (
            <div className="text-center py-20 text-zinc-500">
                <p>{error || 'Playlist not found'}</p>
                <Link to="/" className="text-blue-500 mt-4 block">Go Home</Link>
            </div>
        );
    }

    const firstVideo = playlist.videos?.[0];
    const thumbnail = playlist.firstVideoThumbnailBase64
        ? `data:image/jpeg;base64,${playlist.firstVideoThumbnailBase64}`
        : 'https://images.unsplash.com/photo-1611162617474-5b21e879e113?q=80&w=1000&auto=format&fit=crop';

    return (
        <div className="flex flex-col lg:flex-row gap-8">
            {/* Left Sidebar: Playlist Info */}
            <div className="w-full lg:w-96 lg:sticky lg:top-20 h-fit bg-gradient-to-b from-zinc-900/50 to-zinc-950/50 p-6 rounded-3xl border border-zinc-800/50 backdrop-blur-xl">
                <div className="relative aspect-video rounded-2xl overflow-hidden shadow-2xl mb-6 group">
                    <img src={thumbnail} alt={playlist.playlistName} className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110" />
                    <div className="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                        <Link to={`/watch?v=${firstVideo?.videoId}`} className="bg-white text-black p-4 rounded-full transform scale-90 group-hover:scale-100 transition-transform">
                            <svg className="w-8 h-8" fill="currentColor" viewBox="0 0 24 24"><path d="M8 5v14l11-7z" /></svg>
                        </Link>
                    </div>
                </div>

                <h1 className="text-2xl font-black text-zinc-100 mb-2">{playlist.playlistName}</h1>
                <div className="flex items-center gap-2 mb-4">
                    <Link to={`/channel/${playlist.channelId}`} className="text-sm font-bold text-zinc-300 hover:text-white transition-colors">
                        {playlist.channelName}
                    </Link>
                    <span className="text-zinc-600">•</span>
                    <span className="text-xs font-medium text-zinc-500">{playlist.videoCount} videos</span>
                </div>

                <p className="text-sm text-zinc-400 mb-6 leading-relaxed">
                    {playlist.playlistDesc || 'No description provided.'}
                </p>

                <div className="flex gap-2">
                    <Link to={`/watch?v=${firstVideo?.videoId}`} className="flex-1 bg-white text-black py-2.5 rounded-full font-bold text-center hover:bg-zinc-200 transition-colors">
                        Play all
                    </Link>
                    <button className="px-3 bg-zinc-800 rounded-full hover:bg-zinc-700 transition-colors">
                        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" /></svg>
                    </button>
                </div>
            </div>

            {/* Right side: Video List */}
            <div className="flex-1 space-y-4">
                {playlist.videos?.map((video, index) => (
                    <VideoListItem key={video.videoId} video={video} index={index + 1} />
                ))}
                {(!playlist.videos || playlist.videos.length === 0) && (
                    <div className="text-center py-20 text-zinc-600 font-medium italic">
                        This playlist is empty.
                    </div>
                )}
            </div>
        </div>
    );
}

function VideoListItem({ video, index }: { video: VideoSummary; index: number }) {
    const thumb = video.videoThumbnailBase64
        ? `data:image/jpeg;base64,${video.videoThumbnailBase64}`
        : 'https://images.unsplash.com/photo-1611162617474-5b21e879e113?q=80&w=1000&auto=format&fit=crop';

    return (
        <Link to={`/watch?v=${video.videoId}`} className="flex items-center gap-4 p-2 rounded-2xl hover:bg-zinc-900 transition-colors group">
            <span className="w-6 text-center text-zinc-500 font-bold group-hover:text-zinc-300 transition-colors">{index}</span>
            <div className="w-40 aspect-video rounded-xl overflow-hidden bg-zinc-800 flex-shrink-0">
                <img src={thumb} alt={video.videoName} className="w-full h-full object-cover" />
            </div>
            <div className="flex-1 min-w-0">
                <h3 className="text-zinc-100 font-bold truncate group-hover:text-blue-400 transition-colors">{video.videoName}</h3>
                <p className="text-xs text-zinc-500 mt-1">{video.channelName} • {video.formattedViews}</p>
            </div>
        </Link>
    );
}
