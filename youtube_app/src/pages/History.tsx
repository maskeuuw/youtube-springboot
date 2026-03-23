import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getHistory, clearHistory, removeFromHistory } from '../api/history';
import type { VideoSummary } from '../types';
import VideoCard from '../components/common/VideoCard';

export default function HistoryPage() {
    const [history, setHistory] = useState<VideoSummary[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchHistory();
    }, []);

    const fetchHistory = async () => {
        setLoading(true);
        try {
            const res = await getHistory();
            setHistory(res.data);
        } catch (err: any) {
            console.error('Failed to load history', err);
        } finally {
            setLoading(false);
        }
    };

    const handleClearHistory = async () => {
        if (!window.confirm('Clear all watch history?')) return;
        try {
            await clearHistory();
            setHistory([]);
        } catch (err: any) {
            alert('Failed to clear history');
        }
    };

    const handleRemoveItem = async (videoId: number) => {
        try {
            await removeFromHistory(videoId);
            setHistory(prev => prev.filter(v => v.videoId !== videoId));
        } catch (err: any) {
            alert('Failed to remove item');
        }
    };

    if (loading && history.length === 0) {
        return (
            <div className="animate-pulse space-y-8 px-4 py-6">
                <div className="h-8 bg-zinc-800 rounded w-48 mb-8" />
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                    {[...Array(8)].map((_, i) => (
                        <div key={i} className="space-y-3">
                            <div className="aspect-video bg-zinc-800 rounded-xl" />
                            <div className="h-4 bg-zinc-800 rounded w-3/4" />
                            <div className="h-3 bg-zinc-800 rounded w-1/2" />
                        </div>
                    ))}
                </div>
            </div>
        );
    }

    return (
        <div className="max-w-7xl mx-auto px-4 py-8 space-y-8 animate-in fade-in duration-500">
            <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-zinc-800 pb-8">
                <div>
                    <h1 className="text-3xl font-black text-white flex items-center gap-3">
                        <svg className="w-8 h-8 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                        Watch History
                    </h1>
                    <p className="text-zinc-400 mt-2 font-medium">
                        {history.length} {history.length === 1 ? 'video' : 'videos'} watched recently
                    </p>
                </div>

                {history.length > 0 && (
                    <button
                        onClick={handleClearHistory}
                        className="flex items-center gap-2 px-6 py-2.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-100 font-bold rounded-full transition-all active:scale-95 text-sm"
                    >
                        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                        </svg>
                        Clear all watch history
                    </button>
                )}
            </div>

            {history.length === 0 ? (
                <div className="text-center py-32 space-y-4">
                    <div className="bg-zinc-900 w-20 h-20 rounded-full flex items-center justify-center mx-auto mb-6">
                        <svg className="w-10 h-10 text-zinc-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                    </div>
                    <h2 className="text-xl font-bold text-zinc-100">Your watch history is empty</h2>
                    <p className="text-zinc-500 max-w-sm mx-auto">Videos that you watch will show up here. Start exploring!</p>
                    <Link to="/" className="inline-block mt-4 bg-white text-black px-8 py-3 rounded-full font-bold hover:bg-zinc-200 transition-colors shadow-lg">
                        Browse Videos
                    </Link>
                </div>
            ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-x-4 gap-y-8">
                    {history.map((video) => (
                        <div key={video.videoId} className="relative group">
                            <VideoCard video={video} />
                            <button
                                onClick={() => handleRemoveItem(video.videoId)}
                                className="absolute top-2 right-10 p-1.5 bg-black/60 backdrop-blur-md rounded-full text-white opacity-0 group-hover:opacity-100 transition-opacity hover:bg-red-500 transform hover:scale-110"
                                title="Remove from history"
                            >
                                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                                </svg>
                            </button>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}
