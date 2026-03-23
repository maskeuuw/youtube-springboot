import { Link } from 'react-router-dom';
import { useState, useRef, useEffect } from 'react';
import type { VideoSummary } from '../../types';
import SaveToPlaylistModal from '../features/SaveToPlaylistModal';
import { useAuth } from '../../contexts/AuthContext';

interface VideoCardProps {
  video: VideoSummary;
}

export default function VideoCard({ video }: VideoCardProps) {
  const { user } = useAuth();
  const [showMenu, setShowMenu] = useState(false);
  const [showSaveModal, setShowSaveModal] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  const thumbnail = video.videoThumbnailBase64
    ? `data:image/jpeg;base64,${video.videoThumbnailBase64}`
    : 'https://images.unsplash.com/photo-1611162617474-5b21e879e113?q=80&w=1000&auto=format&fit=crop';

  const channelIcon = video.channelImgBase64
    ? `data:image/jpeg;base64,${video.channelImgBase64}`
    : `https://ui-avatars.com/api/?name=${encodeURIComponent(video.channelName)}&background=random`;

  // Close menu when clicking outside
  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
        setShowMenu(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  return (
    <div className="group cursor-pointer flex flex-col gap-3 relative">
      {/* Thumbnail */}
      <Link to={`/watch?v=${video.videoId}`} className="relative aspect-video rounded-2xl overflow-hidden bg-zinc-900 shadow-xl group-hover:shadow-zinc-500/10 transition-all duration-300">
        <img
          src={thumbnail}
          alt={video.videoName}
          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500 ease-out"
          loading="lazy"
        />
        <div className="absolute bottom-2 right-2 bg-zinc-950/90 text-white text-[10px] font-bold px-1.5 py-0.5 rounded-md backdrop-blur-sm border border-white/10">
          12:45
        </div>
        <div className="absolute inset-0 bg-white/0 group-hover:bg-white/5 transition-colors pointer-events-none" />
      </Link>

      {/* Metadata */}
      <div className="flex gap-3 px-1">
        <Link to={`/channel/${video.channelId}`} className="shrink-0 mt-1">
          <img
            src={channelIcon}
            alt={video.channelName}
            className="w-9 h-9 rounded-full object-cover ring-1 ring-zinc-800"
          />
        </Link>
        <div className="flex-1 min-w-0">
          <Link to={`/watch?v=${video.videoId}`}>
            <h3 className="text-zinc-100 font-bold leading-tight line-clamp-2 group-hover:text-blue-400 transition-colors">
              {video.videoName}
            </h3>
          </Link>
          <div className="mt-1 text-sm text-zinc-400 flex flex-col">
            <Link to={`/channel/${video.channelId}`} className="hover:text-zinc-200 transition-colors truncate">
              {video.channelName}
            </Link>
            <div className="flex items-center gap-1.5 truncate">
              <span>{video.formattedViews || `${video.viewCount} views`}</span>
              <span className="w-0.5 h-0.5 bg-zinc-500 rounded-full" />
              <span>{video.timeAgo || '3 days ago'}</span>
            </div>
          </div>
        </div>

        {/* Menu Button */}
        <div className="relative" ref={menuRef}>
          <button
            onClick={(e) => {
              e.preventDefault();
              e.stopPropagation();
              setShowMenu(!showMenu);
            }}
            className="self-start mt-1 p-1 opacity-0 group-hover:opacity-100 transition-opacity hover:bg-zinc-800 rounded-full"
          >
            <svg className="w-5 h-5 text-zinc-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 5v.01M12 12v.01M12 19v.01M12 6a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2z" />
            </svg>
          </button>

          {/* Simple Dropdown Menu */}
          {showMenu && (
            <div className="absolute right-0 top-8 w-48 bg-zinc-900 border border-zinc-800 rounded-xl shadow-2xl py-1 z-50 animate-in fade-in zoom-in-95 duration-100">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  setShowMenu(false);
                  if (user) {
                    setShowSaveModal(true);
                  } else {
                    alert("Please log in to save to playlists");
                  }
                }}
                className="w-full text-left px-4 py-2 text-sm text-zinc-100 hover:bg-zinc-800 flex items-center gap-3 transition-colors"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v3m0 0v3m0-3h3m-3 0H9m12 0a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                Save to playlist
              </button>
              <button
                className="w-full text-left px-4 py-2 text-sm text-zinc-100 hover:bg-zinc-800 flex items-center gap-3 transition-colors"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" /></svg>
                Share
              </button>
            </div>
          )}
        </div>
      </div>

      {/* Shared Playlist Modal */}
      {showSaveModal && (
        <SaveToPlaylistModal
          videoId={video.videoId}
          onClose={() => setShowSaveModal(false)}
        />
      )}
    </div>
  );
}