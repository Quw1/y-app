import CreatePost from "@/components/CreatePost";
import { Card, CardContent } from "@/components/ui/card";
import { api } from "@/lib/api";
import { useState, useEffect } from "react";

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

    useEffect(() => {
        loadPosts();
    }, []);

    return (
        <div className="space-y-4">
            <CreatePost onPostCreated={loadPosts}/>
            {posts.map((post) => (
                <Card key={post.id} className="shadow">
                    <CardContent className="p-4">
                        <h3 className="font-semibold">{post.authorUsername}</h3>
                        <p>{post.content}</p>
                    </CardContent>
                </Card>
            ))}
        </div>
    );
}