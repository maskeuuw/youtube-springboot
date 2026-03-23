import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { createChannel } from '../api/channels';

export default function CreateChannel() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [channelName, setChannelName] = useState('');
  const [channelDesc, setChannelDesc] = useState('');
  const [channelImage, setChannelImage] = useState<File | null>(null);
  const [imagePreview, setImagePreview] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // If user already has a channel (channelId exists), redirect to that channel
  if (user?.channelId) {
    navigate(`/channel/${user.channelId}`);
    return null;
  }

  const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setChannelImage(file);
      const reader = new FileReader();
      reader.onloadend = () => setImagePreview(reader.result as string);
      reader.readAsDataURL(file);
    } else {
      setChannelImage(null);
      setImagePreview(null);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!channelName.trim()) {
      setError('Channel name is required');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const response = await createChannel(
        channelName,
        channelDesc,
        channelImage || undefined
      );
      if (response.data.success) {
        // Redirect to the new channel page
        navigate(`/channel/${response.data.channel.channelId}`);
      } else {
        setError(response.data.message || 'Failed to create channel');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6">Create Your Channel</h1>

      {error && (
        <div className="mb-4 p-3 bg-red-500/10 border border-red-500/20 rounded-xl text-red-500 text-sm">
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* Channel Name */}
        <div>
          <label className="block text-sm font-medium mb-2">
            Channel Name <span className="text-red-500">*</span>
          </label>
          <input
            type="text"
            value={channelName}
            onChange={(e) => setChannelName(e.target.value)}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-3 px-4 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
            placeholder="e.g., My Awesome Channel"
            required
          />
        </div>

        {/* Channel Description */}
        <div>
          <label className="block text-sm font-medium mb-2">Description</label>
          <textarea
            value={channelDesc}
            onChange={(e) => setChannelDesc(e.target.value)}
            rows={4}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-3 px-4 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
            placeholder="Tell viewers about your channel..."
          />
        </div>

        {/* Channel Image */}
        <div>
          <label className="block text-sm font-medium mb-2">Channel Image (optional)</label>
          <div className="flex items-center gap-4">
            {imagePreview && (
              <div className="w-20 h-20 rounded-full overflow-hidden bg-zinc-800">
                <img src={imagePreview} alt="Preview" className="w-full h-full object-cover" />
              </div>
            )}
            <label className="cursor-pointer bg-zinc-800 hover:bg-zinc-700 px-4 py-2 rounded-xl border border-zinc-700 transition-colors">
              <span>Choose Image</span>
              <input
                type="file"
                accept="image/*"
                onChange={handleImageChange}
                className="hidden"
              />
            </label>
          </div>
        </div>

        {/* Submit */}
        <button
          type="submit"
          disabled={loading}
          className="w-full py-3 bg-blue-600 text-white rounded-xl font-bold hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all"
        >
          {loading ? 'Creating...' : 'Create Channel'}
        </button>
      </form>
    </div>
  );
}