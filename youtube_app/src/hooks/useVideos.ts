import { useEffect, useState } from 'react';
import { getVideos } from '../api/videos';
import type { VideoSummary } from '../types';

// export function useVideos(search?: string, category?: string) {
//   const [videos, setVideos] = useState<VideoSummary[]>([]);
//   const [loading, setLoading] = useState(true);
//   const [error, setError] = useState<string | null>(null);

//   useEffect(() => {
//     setLoading(true);
//     getVideos(search, category)
//       .then(res => setVideos(res.data))
//       .catch(err => setError(err.message))
//       .finally(() => setLoading(false));
//   }, [search, category]);

//   return { videos, loading, error };
// }

export function useVideos(search?: string, categoryId?: number) {
  const [videos, setVideos] = useState<VideoSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);
    getVideos(search, categoryId)
      .then(res => setVideos(res.data))
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, [search, categoryId]);

  return { videos, loading, error };
}