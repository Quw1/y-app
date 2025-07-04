// hooks/usePostHandlers.js
import { api } from "@/lib/api";
import { toast } from "sonner";

export function usePostHandlers(refetch) {
  const handleFollow = async (username, isFollowing) => {
    try {
      if (isFollowing) {
        await api.post(`/users/${username}/unfollow`);
      } else {
        await api.post(`/users/${username}/follow`);
      }
      if (typeof refetch === "function") refetch();
    } catch (error) {
      console.error("Failed to toggle follow for a user", error);
    }
  };

  // const handleUnfollow = async (username) => {
  //   try {
  //     await api.post(`/users/${username}/unfollow`);
  //     if (typeof refetch === "function") refetch();
  //   } catch (error) {
  //     console.error("Failed to unfollow user", error);
  //   }
  // };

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

  const handleDelete = async (postId) => {
    try {
      await api.delete(`/posts/${postId}`);
      if (typeof refetch === "function") refetch();
    } catch (err) {
      console.error("Failed to delete post:", err);
      toast.error("Failed to delete post", {
        description: err.message,
      });
    }
  };

  return { handleFollow, handleLike, handleDelete };
}
