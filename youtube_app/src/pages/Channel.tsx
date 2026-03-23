import { useParams, Link, useSearchParams } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { getChannel, getChannelVideos } from '../api/channels';
import { getChannelPlaylists, createPlaylist } from '../api/playlists';
import { useAuth } from '../contexts/AuthContext';
import type { Channel, VideoSummary, Playlist } from '../types';
import VideoCard from '../components/common/VideoCard';
import CustomizeChannelModal from '../components/features/CustomizeChannelModal';

type Tab = 'home' | 'videos' | 'playlists';

export default function ChannelPage() {
  const { channelId } = useParams<{ channelId: string }>();
  const [searchParams] = useSearchParams();
  const { user } = useAuth();
  const [channel, setChannel] = useState<Channel | null>(null);
  const [videos, setVideos] = useState<VideoSummary[]>([]);
  const [playlists, setPlaylists] = useState<Playlist[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState<Tab>('home');

  // Modal state
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showCustomizeModal, setShowCustomizeModal] = useState(false);
  const [newPlaylistName, setNewPlaylistName] = useState('');
  const [newPlaylistDesc, setNewPlaylistDesc] = useState('');
  const [newPlaylistVisibility, setNewPlaylistVisibility] = useState('public');
  const [creating, setCreating] = useState(false);

  const isOwner = user?.channelId === Number(channelId);

  useEffect(() => {
    const tabParam = searchParams.get('tab') as Tab;
    if (tabParam && ['home', 'videos', 'playlists'].includes(tabParam)) {
      setActiveTab(tabParam);
    }
  }, [searchParams]);

  const fetchData = async () => {
    if (!channelId) return;
    const id = parseInt(channelId);
    setLoading(true);

    try {
      const [channelRes, videosRes, playlistsRes] = await Promise.all([
        getChannel(id),
        getChannelVideos(id),
        getChannelPlaylists(id).catch(() => ({ data: [] }))
      ]);
      setChannel(channelRes.data);
      setVideos(videosRes.data);
      setPlaylists(playlistsRes.data);
    } catch (err: any) {
      setError(err.message || 'Failed to load channel');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [channelId]);

  const handleCreatePlaylist = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newPlaylistName.trim()) return;

    setCreating(true);
    try {
      await createPlaylist(newPlaylistName, newPlaylistDesc, newPlaylistVisibility);
      setShowCreateModal(false);
      setNewPlaylistName('');
      setNewPlaylistDesc('');
      fetchData(); // Refresh list
    } catch (err: any) {
      alert(err.message || 'Failed to create playlist');
    } finally {
      setCreating(false);
    }
  };

  if (loading) {
    return (
      <div className="animate-pulse space-y-6">
        <div className="h-48 bg-zinc-800 rounded-2xl"></div>
        <div className="flex gap-4">
          <div className="w-24 h-24 bg-zinc-800 rounded-full"></div>
          <div className="flex-1 space-y-3">
            <div className="h-8 bg-zinc-800 rounded w-1/3"></div>
            <div className="h-4 bg-zinc-800 rounded w-1/4"></div>
          </div>
        </div>
      </div>
    );
  }

  if (error || !channel) {
    return (
      <div className="text-center py-20">
        <p className="text-red-500">{error || 'Channel not found'}</p>
        <Link to="/" className="text-blue-500 hover:underline mt-4 block">Go Home</Link>
      </div>
    );
  }

  const channelAvatar = channel.channelImgBase64
    ? `data:image/jpeg;base64,${channel.channelImgBase64}`
    : `https://ui-avatars.com/api/?name=${encodeURIComponent(channel.channelName)}&background=random`;

  const tabs: { id: Tab; label: string }[] = [
    { id: 'home', label: 'Home' },
    { id: 'videos', label: 'Videos' },
    { id: 'playlists', label: 'Playlists' },
  ];

  return (
    <div className="space-y-6 relative">
      {/* Channel Banner */}
      <div className="h-48 bg-gradient-to-r from-indigo-900 to-purple-900 rounded-2xl shadow-inner"></div>

      {/* Channel Info */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6 px-4">
        <div className="flex items-center gap-6">
          <img
            src={channelAvatar}
            alt={channel.channelName}
            className="w-24 h-24 rounded-full object-cover border-4 border-zinc-800 shadow-xl"
          />
          <div>
            <h1 className="text-3xl font-bold flex items-center gap-2">
              {channel.channelName}
              {channel.verified && (
                <svg className="w-6 h-6 text-blue-400" fill="currentColor" viewBox="0 0 20 20">
                  <path d="M6.267 3.455a3.066 3.066 0 001.745-.723 3.066 3.066 0 013.976 0 3.066 3.066 0 001.745.723 3.066 3.066 0 012.812 2.812c.051.64.3 1.241.723 1.745a3.066 3.066 0 010 3.976 3.066 3.066 0 00-.723 1.745 3.066 3.066 0 01-2.812 2.812 3.066 3.066 0 00-1.745.723 3.066 3.066 0 01-3.976 0 3.066 3.066 0 00-1.745-.723 3.066 3.066 0 01-2.812-2.812 3.066 3.066 0 00-.723-1.745 3.066 3.066 0 010-3.976 3.066 3.066 0 00.723-1.745 3.066 3.066 0 012.812-2.812z" />
                </svg>
              )}
            </h1>
            <p className="text-zinc-400 mt-1">
              {channel.subscriberCount?.toLocaleString()} subscribers • {channel.videoCount} videos
            </p>
            {channel.channelDesc && (
              <p className="text-zinc-300 mt-2 max-w-2xl line-clamp-2 text-sm leading-relaxed">{channel.channelDesc}</p>
            )}
          </div>
        </div>

        {isOwner ? (
          <button
            onClick={() => setShowCustomizeModal(true)}
            className="bg-zinc-100 text-zinc-950 px-6 py-2.5 rounded-full font-bold hover:bg-zinc-200 transition-colors self-start md:self-auto shadow-lg active:scale-95"
          >
            Customize Channel
          </button>
        ) : (
          <button className="bg-zinc-100 text-zinc-950 px-6 py-2.5 rounded-full font-bold hover:bg-zinc-200 transition-colors self-start md:self-auto shadow-lg active:scale-95">
            Subscribe
          </button>
        )}
      </div>

      {/* Tabs */}
      <div className="border-b border-zinc-800 px-4 flex gap-6 mt-4">
        {tabs.map((tab) => (
          <button
            key={tab.id}
            onClick={() => setActiveTab(tab.id)}
            className={`pb-3 font-semibold text-sm relative px-2 transition-colors ${activeTab === tab.id ? 'text-zinc-100' : 'text-zinc-400 hover:text-zinc-200'
              }`}
          >
            {tab.label}
            {activeTab === tab.id && (
              <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-zinc-100 rounded-t-full" />
            )}
          </button>
        ))}
      </div>

      {/* Tab Content */}
      <div className="px-4 py-4">

        {/* HOME TAB */}
        {activeTab === 'home' && (
          <div className="space-y-8 animate-in fade-in slide-in-from-bottom-2 duration-500">
            {videos.length > 0 && (
              <div>
                <h2 className="text-lg font-bold mb-4">Latest Videos</h2>
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                  {videos.slice(0, 4).map(video => (
                    <VideoCard key={video.videoId} video={video} />
                  ))}
                </div>
              </div>
            )}

            {playlists.length > 0 && (
              <div>
                <h2 className="text-lg font-bold mb-4">Featured Playlists</h2>
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                  {playlists.slice(0, 4).map(playlist => (
                    <PlaylistCard key={playlist.playlistId} playlist={playlist} />
                  ))}
                </div>
              </div>
            )}

            {videos.length === 0 && playlists.length === 0 && (
              <p className="text-zinc-500 py-20 text-center font-medium italic">This channel doesn't have any content yet.</p>
            )}
          </div>
        )}

        {/* VIDEOS TAB */}
        {activeTab === 'videos' && (
          <div className="animate-in fade-in slide-in-from-bottom-2 duration-500">
            <div className="flex gap-2 mb-6">
              <button className="bg-zinc-100 text-zinc-950 px-3 py-1.5 rounded-lg text-sm font-semibold">Latest</button>
              <button className="bg-zinc-800 text-zinc-100 hover:bg-zinc-700 px-3 py-1.5 rounded-lg text-sm font-semibold transition-colors">Popular</button>
            </div>
            {videos.length === 0 ? (
              <p className="text-zinc-500 py-10">No videos yet</p>
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                {videos.map(video => (
                  <VideoCard key={video.videoId} video={video} />
                ))}
              </div>
            )}
          </div>
        )}

        {/* PLAYLISTS TAB */}
        {activeTab === 'playlists' && (
          <div className="animate-in fade-in slide-in-from-bottom-2 duration-500">
            <div className="flex justify-between items-center mb-6">
              <h2 className="text-lg font-bold">Created Playlists</h2>
              {isOwner && (
                <button
                  onClick={() => setShowCreateModal(true)}
                  className="text-sm font-bold bg-zinc-800 hover:bg-zinc-700 text-blue-400 hover:text-blue-300 px-4 py-2 rounded-full transition-all border border-blue-500/20"
                >
                  + New Playlist
                </button>
              )}
            </div>
            {playlists.length === 0 ? (
              <p className="text-zinc-500 py-10">No playlists yet</p>
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                {playlists.map(playlist => (
                  <PlaylistCard key={playlist.playlistId} playlist={playlist} />
                ))}
              </div>
            )}
          </div>
        )}
      </div>
  
      {/* CREATE PLAYLIST MODAL */}
      {showCreateModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in">
          <div className="bg-zinc-900 w-full max-w-md p-6 rounded-3xl border border-zinc-800 shadow-2xl animate-in zoom-in-95 duration-200">
            <h2 className="text-xl font-black mb-6">Create Playlist</h2>
            <form onSubmit={handleCreatePlaylist} className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-zinc-500 uppercase mb-1.5 ml-1">Name</label>
                <input
                  type="text"
                  value={newPlaylistName}
                  onChange={(e) => setNewPlaylistName(e.target.value)}
                  placeholder="Enter playlist name..."
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-4 py-2.5 text-zinc-100 focus:outline-none focus:border-blue-500 transition-colors"
                  required
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-zinc-500 uppercase mb-1.5 ml-1">Description (Optional)</label>
                <textarea
                  value={newPlaylistDesc}
                  onChange={(e) => setNewPlaylistDesc(e.target.value)}
                  placeholder="What's this playlist about?"
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-4 py-2.5 text-zinc-100 focus:outline-none focus:border-blue-500 transition-colors h-24 resize-none"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-zinc-500 uppercase mb-1.5 ml-1">Privacy</label>
                <select
                  value={newPlaylistVisibility}
                  onChange={(e) => setNewPlaylistVisibility(e.target.value)}
                  className="w-full bg-zinc-950 border border-zinc-800 rounded-xl px-4 py-2.5 text-zinc-100 focus:outline-none focus:border-blue-500 transition-colors"
                >
                  <option value="public">Public</option>
                  <option value="private">Private</option>
                </select>
              </div>

              <div className="flex gap-3 mt-8">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="flex-1 bg-zinc-800 hover:bg-zinc-700 text-zinc-100 py-2.5 rounded-full font-bold transition-colors"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={creating || !newPlaylistName.trim()}
                  className="flex-1 bg-white text-black py-2.5 rounded-full font-bold hover:bg-zinc-200 transition-colors disabled:opacity-50"
                >
                  {creating ? 'Creating...' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* CUSTOMIZE CHANNEL MODAL */}
      {showCustomizeModal && channel && (
        <CustomizeChannelModal
          channel={channel}
          onClose={() => setShowCustomizeModal(false)}
          onUpdate={(updated) => {
            setChannel(updated);
            // Optionally update user context if needed
          }}
        />
      )}
    </div>
  );
}

function PlaylistCard({ playlist }: { playlist: Playlist }) {
  const thumbnail = playlist.firstVideoThumbnailBase64
    ? `data:image/jpeg;base64,${playlist.firstVideoThumbnailBase64}`
    : 'https://images.unsplash.com/photo-1611162617474-5b21e879e113?q=80&w=1000&auto=format&fit=crop';

  return (
    <div className="group cursor-pointer flex flex-col gap-2">
      <Link to={`/playlist/${playlist.playlistId}`} className="relative aspect-video rounded-xl overflow-hidden bg-zinc-900 shadow-xl group-hover:shadow-zinc-500/10 transition-all duration-300">
        <img
          src={thumbnail}
          alt={playlist.playlistName}
          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500 ease-out opacity-80"
          loading="lazy"
        />
        <div className="absolute right-0 top-0 bottom-0 w-1/3 bg-black/60 backdrop-blur-sm flex flex-col items-center justify-center gap-1 border-l border-white/10">
          <svg className="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 10h16M4 14h16M4 18h16" />
          </svg>
          <span className="text-white text-xs font-bold">{playlist.videoCount}</span>
        </div>
        <div className="absolute inset-0 bg-black/10 group-hover:bg-black/0 transition-colors" />
      </Link>
      <div>
        <Link to={`/playlist/${playlist.playlistId}`}>
          <h3 className="text-zinc-100 font-bold leading-tight line-clamp-2 group-hover:text-blue-400 transition-colors text-sm">
            {playlist.playlistName}
          </h3>
        </Link>
        <p className="text-[10px] text-zinc-500 mt-1 uppercase tracking-wider font-bold">View full playlist</p>
      </div>
    </div>
  );
}