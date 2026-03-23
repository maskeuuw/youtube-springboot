import { Link, useNavigate } from "react-router-dom";
import { useState, useEffect, useRef } from "react";
import { useAuth } from "../../contexts/AuthContext";

interface NavbarProps {
  onToggleSidebar: () => void;
}

export default function Navbar({ onToggleSidebar }: NavbarProps) {
  const { user, logout } = useAuth();
  const [searchQuery, setSearchQuery] = useState("");
  const [isProfileOpen, setIsProfileOpen] = useState(false);
  const navigate = useNavigate();
  const menuRef = useRef<HTMLDivElement>(null);

  // Close menu when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
        setIsProfileOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/?search=${encodeURIComponent(searchQuery)}`);
    }
  };

  const toggleProfile = () => {
    setIsProfileOpen((prev) => !prev);
  };

  return (
    <nav className="fixed top-0 left-0 right-0 h-14 bg-zinc-950/80 backdrop-blur-md border-b border-zinc-800 z-50 flex items-center justify-between px-4">
      <div className="flex items-center gap-4">
        <button
          onClick={onToggleSidebar}
          className="p-2 hover:bg-zinc-800 rounded-full transition-colors hidden md:block"
        >
          <svg
            className="w-6 h-6"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M4 6h16M4 12h16M4 18h16"
            />
          </svg>
        </button>
        <Link to="/" className="flex items-center gap-1 group">
          <div className="bg-red-600 p-1 rounded-lg group-hover:bg-red-500 transition-colors">
            <svg
              className="w-5 h-5 text-white"
              fill="currentColor"
              viewBox="0 0 24 24"
            >
              <path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505a3.017 3.017 0 0 0-2.122 2.136C0 8.055 0 12 0 12s0 3.945.501 5.814a3.015 3.015 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.945 24 12 24 12s0-3.945-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z" />
            </svg>
          </div>
          <span className="text-xl font-bold tracking-tighter">YouTube</span>
        </Link>
      </div>

      <form
        onSubmit={handleSearch}
        className="flex-1 max-w-2xl px-8 hidden sm:flex"
      >
        <div className="flex w-full">
          <input
            type="text"
            placeholder="Search"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full bg-zinc-900 border border-zinc-700 rounded-l-full py-1.5 px-5 focus:outline-none focus:border-blue-500 placeholder-zinc-500"
          />
          <button className="bg-zinc-800 border-l-0 border border-zinc-700 rounded-r-full px-6 hover:bg-zinc-700 transition-colors">
            <svg
              className="w-5 h-5 opacity-70"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
              />
            </svg>
          </button>
        </div>
      </form>

      <div className="flex items-center gap-2">
        {user ? (
          <div className="flex items-center gap-4">
            <button className="p-2 hover:bg-zinc-800 rounded-full hidden lg:block text-zinc-100">
              <svg
                className="w-6 h-6"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z"
                />
              </svg>
            </button>

            {/* Profile Dropdown Container */}
            <div className="relative" ref={menuRef}>
              <button
                onClick={toggleProfile}
                className="w-8 h-8 rounded-full bg-gradient-to-tr from-indigo-500 to-purple-500 flex items-center justify-center font-bold text-sm text-white transition-transform active:scale-95"
              >
                {user.userName[0].toUpperCase()}
              </button>

              {/* Dropdown Menu - Controlled by isProfileOpen */}
              {isProfileOpen && (
                <div className="absolute right-0 mt-2 w-64 bg-zinc-900 border border-zinc-800 rounded-xl py-2 shadow-2xl z-[60]">
                  <div className="px-4 py-3 border-b border-zinc-800 mb-2">
                    <p className="font-semibold truncate text-zinc-100">
                      {user.userName}
                    </p>
                    <p className="text-xs text-zinc-400 truncate">
                      {user.userEmail}
                    </p>
                  </div>
                  {user.channelId ? (
                    <Link
                      to={`/channel/${user.channelId}`}
                      className="block px-4 py-2 hover:bg-zinc-800 text-sm text-zinc-200"
                      onClick={() => setIsProfileOpen(false)}
                    >
                      Your Channel
                    </Link>
                  ) : (
                    <Link
                      to="/create-channel"
                      className="block px-4 py-2 hover:bg-zinc-800 text-sm text-zinc-200"
                      onClick={() => setIsProfileOpen(false)}
                    >
                      Create Channel
                    </Link>
                  )}
                  {user.channelId && (
                    <>
                      <Link
                        to="/upload"
                        className="block px-4 py-2 hover:bg-zinc-800 text-sm text-zinc-200"
                        onClick={() => setIsProfileOpen(false)}
                      >
                        Upload Video
                      </Link>
                      <hr className="border-zinc-800 my-1" />
                    </>
                  )}
                  <button
                    onClick={() => {
                      setIsProfileOpen(false);
                      logout();
                    }}
                    className="w-full text-left block px-4 py-2 hover:bg-zinc-800 text-sm text-red-400"
                  >
                    Sign Out
                  </button>
                </div>
              )}
            </div>
          </div>
        ) : (
          <Link
            to="/login"
            className="flex items-center gap-2 border border-zinc-700 hover:bg-blue-900/20 hover:border-blue-800 text-blue-400 font-medium px-3 py-1.5 rounded-full transition-all text-sm"
          >
            <svg
              className="w-5 h-5"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"
              />
            </svg>
            Sign In
          </Link>
        )}
      </div>
    </nav>
  );
}
