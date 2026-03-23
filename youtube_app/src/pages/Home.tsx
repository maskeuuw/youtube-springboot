import { useSearchParams } from 'react-router-dom';
import { useVideos } from '../hooks/useVideos';
import { getCategories,type Category } from '../api/categories';
import VideoCard from '../components/common/VideoCard';
import { useState, useEffect } from 'react';

export default function Home() {
  const [searchParams, setSearchParams] = useSearchParams();
  const categoryIdParam = searchParams.get('category');
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(
    categoryIdParam ? Number(categoryIdParam) : null
  );
  const [categories, setCategories] = useState<Category[]>([]);
  const { videos, loading, error } = useVideos(undefined, selectedCategoryId ?? undefined);

  // Fetch categories on mount
  useEffect(() => {
    getCategories()
      .then(setCategories)
      .catch(console.error);
  }, []);

  const handleCategorySelect = (categoryId: number | null) => {
    setSelectedCategoryId(categoryId);
    if (categoryId) {
      setSearchParams({ category: String(categoryId) });
    } else {
      setSearchParams({});
    }
  };

  if (loading) {
    return ( /* existing loading skeleton */ "");
  }

  if (error) {
    return ( /* existing error display */ "");
  }

  return (
    <div className="space-y-6">
      {/* Horizontal Categories */}
      <div className="sticky top-14 -mx-4 px-4 py-3 bg-zinc-950/80 backdrop-blur-md z-30">
        <div className="flex gap-3 overflow-x-auto no-scrollbar pb-1">
          <button
            onClick={() => handleCategorySelect(null)}
            className={`px-3 py-1.5 rounded-lg text-sm font-medium whitespace-nowrap transition-all ${
              selectedCategoryId === null
                ? 'bg-zinc-100 text-zinc-950 shadow-lg shadow-white/5'
                : 'bg-zinc-900 text-zinc-300 hover:bg-zinc-800'
            }`}
          >
            All
          </button>
          {categories.map((cat) => (
            <button
              key={cat.categoryId}
              onClick={() => handleCategorySelect(cat.categoryId)}
              className={`px-3 py-1.5 rounded-lg text-sm font-medium whitespace-nowrap transition-all ${
                selectedCategoryId === cat.categoryId
                  ? 'bg-zinc-100 text-zinc-950 shadow-lg shadow-white/5'
                  : 'bg-zinc-900 text-zinc-300 hover:bg-zinc-800'
              }`}
            >
              {cat.categoryName}
            </button>
          ))}
        </div>
      </div>

      {/* Video Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 gap-x-4 gap-y-10 animate-fade-in">
        {videos.map(video => (
          <VideoCard key={video.videoId} video={video} />
        ))}
      </div>

      {videos.length === 0 && !loading && (
        <div className="flex flex-col items-center justify-center py-20 text-zinc-500">
          {/* existing empty state */}
        </div>
      )}
    </div>
  );
}