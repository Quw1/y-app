// hooks/usePostHandlers.js
import { api } from "@/lib/api";

export function usePostHandlers(refetch) {
  const handleFollow = async (username) => {
    try {
      await api.post(`/users/${username}/follow`);
      if (typeof refetch === "function") refetch();
    } catch (error) {
      console.error("Failed to follow user", error);
    }
  };

  const handleUnfollow = async (username) => {
    try {
      await api.post(`/users/${username}/unfollow`);
      if (typeof refetch === "function") refetch();
    } catch (error) {
      console.error("Failed to unfollow user", error);
    }
  };

  const handleLike = async (postId, liked) => {
    try {
      if (liked) {
        await api.post(`/posts/${postId}/unlike`);
      } else {
        await api.post(`/posts/${postId}/like`);
      }
      if (typeof refetch === "function") refetch();
    } catch (error) {
      console.error("Failed to toggle like", error);
    }
  };

  return { handleFollow, handleUnfollow, handleLike };
}
