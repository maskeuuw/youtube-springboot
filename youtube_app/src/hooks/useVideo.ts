import { useEffect, useState } from 'react';
import { getVideo } from '../api/videos';
import type { Video } from '../types';

export function useVideo(videoId: number, userId?: number) {
  const [video, setVideo] = useState<Video | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getVideo(videoId, userId)
      .then(res => setVideo(res.data))
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, [videoId, userId]);

  return { video, loading, error };
}