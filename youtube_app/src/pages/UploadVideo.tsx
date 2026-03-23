import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../contexts/AuthContext";
import { uploadVideo } from "../api/videos";
import { getCategories, type Category } from "../api/categories"; // new import

export default function UploadVideo() {
  const { user } = useAuth();
  const navigate = useNavigate();

  // Redirect if user has no channel
  if (!user?.channelId) {
    navigate("/create-channel");
    return null;
  }

  const [videoFile, setVideoFile] = useState<File | null>(null);
  const [thumbnail, setThumbnail] = useState<File | null>(null);
  const [thumbnailPreview, setThumbnailPreview] = useState<string | null>(null);
  const [videoName, setVideoName] = useState("");
  const [videoDesc, setVideoDesc] = useState("");
  const [visibility, setVisibility] = useState("public_visibility");
  const [categories, setCategories] = useState<Category[]>([]);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | "">(""); // number or empty string for "None"
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [uploadProgress, setUploadProgress] = useState(0);

  // Fetch categories on mount
  useEffect(() => {
    getCategories()
      .then(setCategories)
      .catch(err => console.error("Failed to load categories", err));
  }, []);

  const handleVideoChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setVideoFile(file);
    }
  };

  const handleThumbnailChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setThumbnail(file);
      const reader = new FileReader();
      reader.onloadend = () => setThumbnailPreview(reader.result as string);
      reader.readAsDataURL(file);
    } else {
      setThumbnail(null);
      setThumbnailPreview(null);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!videoFile) {
      setError("Please select a video file");
      return;
    }
    if (!videoName.trim()) {
      setError("Video title is required");
      return;
    }

    setLoading(true);
    setError("");
    setUploadProgress(0);

    try {
      const response = await uploadVideo(
        videoFile,
        videoName,
        videoDesc,
        visibility,
        selectedCategoryId || undefined, // pass number or undefined
        thumbnail || undefined,
        (progress) => setUploadProgress(progress),
      );
      if (response.data.success) {
        navigate("/");
      } else {
        setError(response.data.message || "Upload failed");
      }
    } catch (err: any) {
      setError(
        err.response?.data?.message || "An error occurred during upload",
      );
    } finally {
      setLoading(false);
      setUploadProgress(0);
    }
  };

  return (
    <div className="max-w-3xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6">Upload Video</h1>

      {error && (
        <div className="mb-4 p-3 bg-red-500/10 border border-red-500/20 rounded-xl text-red-500 text-sm">
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* Video File */}
        <div>
          <label className="block text-sm font-medium mb-2">
            Video File <span className="text-red-500">*</span>
          </label>
          <input
            type="file"
            accept="video/*"
            onChange={handleVideoChange}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-2 px-4 file:mr-4 file:py-1 file:px-3 file:rounded-full file:border-0 file:text-sm file:bg-blue-600 file:text-white hover:file:bg-blue-500"
            required
          />
          {videoFile && (
            <p className="text-xs text-zinc-400 mt-1">
              {videoFile.name} ({(videoFile.size / (1024 * 1024)).toFixed(2)}{" "}
              MB)
            </p>
          )}
        </div>

        {/* Video Title */}
        <div>
          <label className="block text-sm font-medium mb-2">
            Video Title <span className="text-red-500">*</span>
          </label>
          <input
            type="text"
            value={videoName}
            onChange={(e) => setVideoName(e.target.value)}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-3 px-4 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
            placeholder="e.g., My Awesome Video"
            required
          />
        </div>

        {/* Description */}
        <div>
          <label className="block text-sm font-medium mb-2">Description</label>
          <textarea
            value={videoDesc}
            onChange={(e) => setVideoDesc(e.target.value)}
            rows={4}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-3 px-4 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
            placeholder="Tell viewers about your video..."
          />
        </div>

        {/* Visibility */}
        <div>
          <label className="block text-sm font-medium mb-2">Visibility</label>
          <select
            value={visibility}
            onChange={(e) => setVisibility(e.target.value)}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-3 px-4 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
          >
            <option value="public_visibility">Public</option>
            <option value="private_visibility">Private</option>
          </select>
        </div>

        {/* Category - dynamic from backend */}
        <div>
          <label className="block text-sm font-medium mb-2">Category</label>
          <select
            value={selectedCategoryId}
            onChange={(e) => setSelectedCategoryId(e.target.value ? Number(e.target.value) : "")}
            className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-3 px-4 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
          >
            <option value="">None</option>
            {categories.map((cat) => (
              <option key={cat.categoryId} value={cat.categoryId}>
                {cat.categoryName}
              </option>
            ))}
          </select>
        </div>

        {/* Thumbnail */}
        <div>
          <label className="block text-sm font-medium mb-2">
            Thumbnail (optional)
          </label>
          <div className="flex items-start gap-4">
            {thumbnailPreview && (
              <div className="w-32 aspect-video bg-zinc-800 rounded-lg overflow-hidden">
                <img
                  src={thumbnailPreview}
                  alt="Thumbnail preview"
                  className="w-full h-full object-cover"
                />
              </div>
            )}
            <div className="flex-1">
              <input
                type="file"
                accept="image/*"
                onChange={handleThumbnailChange}
                className="w-full bg-zinc-800 border border-zinc-700 rounded-xl py-2 px-4 file:mr-4 file:py-1 file:px-3 file:rounded-full file:border-0 file:text-sm file:bg-zinc-700 file:text-white hover:file:bg-zinc-600"
              />
            </div>
          </div>
        </div>

        {/* Progress bar */}
        {loading && uploadProgress > 0 && (
          <div className="w-full bg-zinc-800 rounded-full h-2.5">
            <div
              className="bg-blue-600 h-2.5 rounded-full transition-all duration-300"
              style={{ width: `${uploadProgress}%` }}
            ></div>
          </div>
        )}

        {/* Submit */}
        <button
          type="submit"
          disabled={loading}
          className="w-full py-3 bg-blue-600 text-white rounded-xl font-bold hover:bg-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all"
        >
          {loading ? `Uploading... ${uploadProgress}%` : "Upload Video"}
        </button>
      </form>
    </div>
  );
}