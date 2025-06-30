import CreatePost from "@/components/CreatePost";
import { api } from "@/lib/api";
import { useState, useEffect } from "react";
import Post from "./Post";
import { usePostHandlers } from "@/hooks/usePostHandlers";

export default function Feed() {
    const [posts, setPosts] = useState([]);
    // eslint-disable-next-line no-unused-vars
    const [loading, setLoading] = useState(true);

    const loadPosts = async () => {
        api.get("/posts")
            .then((res) => {
                setPosts(res.data);
                setLoading(false);
            })
            .catch((err) => {
                console.error("Failed to fetch posts:", err);
                setLoading(false);
            });
    };

    const { handleFollow, handleUnfollow, handleLike } = usePostHandlers(loadPosts);

    useEffect(() => {
        loadPosts();
    }, []);

    return (
        <div className="space-y-4">
            <CreatePost onPostCreated={loadPosts} />
            {posts.map((post) => (
                <Post
                    post={post}
                    handleFollow={handleFollow}
                    handleUnfollow={handleUnfollow}
                    handleLike={handleLike}
                />
            )
            )}
        </div>
    );
}