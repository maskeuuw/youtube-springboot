import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';

interface SidebarProps {
    isOpen: boolean;
}

export default function Sidebar({ isOpen }: SidebarProps) {
    const location = useLocation();
    const { user } = useAuth();

    const menuItems = [
        { name: 'Home', icon: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6', path: '/' },
        { name: 'Trending', icon: 'M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 .5-5 2.5-7 3 10 1 15 1 15z', path: '/trending' },
        { name: 'Subscriptions', icon: 'M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z', path: '/subscriptions' },
    ];

    const secondaryItems = [
        { name: 'Library', icon: 'M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253', path: '/library' },
        { name: 'History', icon: 'M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z', path: '/history' },
        {
            name: 'Your Videos',
            icon: 'M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z',
            path: user && user.channelId ? `/channel/${user.channelId}?tab=videos` : '/login'
        },
    ];

    // Build the secondary list only if user is logged in
    const authenticatedSecondaryItems = user ? [...secondaryItems] : [];
    if (user && user.channelId) {
        authenticatedSecondaryItems.push({
            name: 'Playlists',
            icon: 'M4 6h16M4 10h16M4 14h16M4 18h16',
            path: `/channel/${user.channelId}?tab=playlists`
        });
    }

    return (
        <aside className={`fixed left-0 top-14 bottom-0 bg-zinc-950 border-r border-zinc-900 transition-all duration-300 z-40 overflow-y-auto ${isOpen ? 'w-64' : 'w-20'}`}>
            <div className="py-3 px-3">
                {menuItems.map((item) => (
                    <Link
                        key={item.name}
                        to={item.path}
                        className={`flex items-center gap-5 px-3 py-2.5 rounded-xl transition-colors mb-1 ${location.pathname === item.path ? 'bg-zinc-800' : 'hover:bg-zinc-900'
                            }`}
                    >
                        <svg className={`w-6 h-6 ${location.pathname === item.path ? 'text-white' : 'text-zinc-400'}`} fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d={item.icon} />
                        </svg>
                        <span className={`text-sm font-medium whitespace-nowrap overflow-hidden transition-all ${isOpen ? 'opacity-100 max-w-full' : 'opacity-0 max-w-0'}`}>
                            {item.name}
                        </span>
                    </Link>
                ))}

                {/* Only show secondary section divider and items if user is logged in */}
                {user && (
                    <>
                        <div className="my-4 border-t border-zinc-800 mx-3"></div>

                        {authenticatedSecondaryItems.map((item) => (
                            <Link
                                key={item.name}
                                to={item.path}
                                className={`flex items-center gap-5 px-3 py-2.5 rounded-xl transition-colors mb-1 ${location.pathname === item.path ||
                                    (location.search.includes('tab=playlists') && item.name === 'Playlists') ||
                                    (location.search.includes('tab=videos') && item.name === 'Your Videos')
                                    ? 'bg-zinc-800' : 'hover:bg-zinc-900'
                                    }`}
                            >
                                <svg className={`w-6 h-6 ${location.pathname === item.path ? 'text-white' : 'text-zinc-400'}`} fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d={item.icon} />
                                </svg>
                                <span className={`text-sm font-medium whitespace-nowrap overflow-hidden transition-all ${isOpen ? 'opacity-100 max-w-full' : 'opacity-0 max-w-0'}`}>
                                    {item.name}
                                </span>
                            </Link>
                        ))}
                    </>
                )}
            </div>
        </aside>
    );
}
