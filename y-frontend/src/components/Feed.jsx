import CreatePost from "@/components/CreatePost";
import { useState, useEffect } from "react";
import Post from "./Post";
import { usePostHandlers } from "@/hooks/usePostHandlers";
import { useAuth } from "@/hooks/useAuth";
import { Skeleton } from "./ui/skeleton";
import { toast } from "sonner";
import PostSkeletons from "./PostSkeletons";

export default function Feed({ loadPostsFunc, allowCreate = false }) {
    const [posts, setPosts] = useState([]);
    const [loading, setLoading] = useState(true);

    const { authReady } = useAuth();

    const loadPosts = async () => {
        try {
            const data = await loadPostsFunc();
            setPosts(data);
        } catch (err) {
            console.error("Failed to load posts:", err);
            toast.error("Failed to load posts", {
                description: err.message,
            });
        } finally {
            setLoading(false);
        }
    };

    const { handleFollow, handleLike } = usePostHandlers(loadPosts);

    useEffect(() => {
        setLoading(true);
        if (!authReady) return;
        loadPosts();
    }, [authReady]);

    return (
        <div className="space-y-4">
            {allowCreate && <CreatePost onPostCreated={loadPosts} />}
            {loading ? (
                <PostSkeletons/>
            ) :
                (
                    posts.map((post) => (
                        <Post
                            key={post.id}
                            post={post}
                            handleFollow={handleFollow}
                            handleLike={handleLike}
                        />
                    )
                    )
                )}
        </div>
    );
}