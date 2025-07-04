import CreatePost from "@/components/CreatePost";
import { api } from "@/lib/api";
import { useState, useEffect } from "react";
import Post from "./Post";
import { usePostHandlers } from "@/hooks/usePostHandlers";
import { useAuth } from "@/hooks/useAuth";
import { Skeleton } from "./ui/skeleton";
import { toast } from "sonner";

export default function Feed() {
    const [posts, setPosts] = useState([]);
    // eslint-disable-next-line no-unused-vars
    const [loading, setLoading] = useState(true);

    const { authReady } = useAuth();

    const loadPosts = async () => {
        api.get("/posts")
            .then((res) => {
                setPosts(res.data);
                setLoading(false);
            })
            .catch((err) => {
                console.error("Failed to fetch posts:", err);
                setLoading(false);
                toast.error("Failed to fetch posts", {
                    description: err.message,
                });
            });
    };

    const { handleFollow, handleUnfollow, handleLike } = usePostHandlers(loadPosts);

    useEffect(() => {
        setLoading(true);
        if (!authReady) return;
        loadPosts();
    }, [authReady]);

    return (
        <div className="space-y-4">
            <CreatePost onPostCreated={loadPosts} />
            {loading ? (
                <div className="space-y-4">
                    {[...Array(3)].map((_, i) => (
                        <div key={i} className="p-4 border rounded shadow space-y-2">
                            <div className="flex justify-between items-center">
                                <Skeleton className="h-4 w-32" />
                                <Skeleton className="h-8 w-20 rounded" />
                            </div>
                            <Skeleton className="h-4 w-full" />
                            <Skeleton className="h-4 w-5/6" />
                            <Skeleton className="h-8 w-24" />
                        </div>
                    ))}
                </div>
            ) :
                (
                    posts.map((post) => (
                        <Post
                            key={post.id}
                            post={post}
                            handleFollow={handleFollow}
                            handleUnfollow={handleUnfollow}
                            handleLike={handleLike}
                        />
                    )
                    )
                )}
        </div>
    );
}