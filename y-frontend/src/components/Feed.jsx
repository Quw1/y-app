import CreatePost from "@/components/CreatePost";
import { Card, CardContent } from "@/components/ui/card";
import { api } from "@/lib/api";
import { useState, useEffect } from "react";
import { Button } from "./ui/button";
import {
  AlertDialog,
  AlertDialogTrigger,
  AlertDialogContent,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogCancel,
  AlertDialogAction,
} from "@/components/ui/alert-dialog";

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

    const handleLike = async (postId, likedByCurrentUser) => {
        try {
            const endpoint = likedByCurrentUser ? 'unlike' : 'like';
            await api.post(`/posts/${postId}/${endpoint}`);
            loadPosts();
        } catch (err) {
            console.error("Error liking post", err);
        }
    };

    const handleFollow = async (authorId) => {
        try {
            await api.post(`/users/${authorId}/follow`);
            loadPosts();
        } catch (err) {
            console.error("Error following user", err);
        }
    };

    const handleUnfollow = async (authorId) => {
        try {
            await api.post(`/users/${authorId}/unfollow`);
            loadPosts();
        } catch (err) {
            console.error("Error following user", err);
        }
    };

    useEffect(() => {
        loadPosts();
    }, []);

    return (
        <div className="space-y-4">
            <CreatePost onPostCreated={loadPosts} />
            {posts.map((post) => {
                console.log(post);
                return (
                    <Card key={post.id} className="shadow">
                        <CardContent className="p-4 space-y-2">
                            <div className="flex justify-between items-center">
                                <h3 className="font-semibold">{post.authorUsername}</h3>
                                {post.followingAuthor !== null &&
                                    (post.followingAuthor ? (
                                        <AlertDialog>
                                            <AlertDialogTrigger asChild>
                                                <Button
                                                    variant="ghost"
                                                    size="sm"
                                                >
                                                    Following
                                                </Button>
                                            </AlertDialogTrigger>
                                            <AlertDialogContent>
                                                <AlertDialogHeader>
                                                    <AlertDialogTitle>Unfollow {post.authorUsername}?</AlertDialogTitle>
                                                    <AlertDialogDescription>
                                                        Are you sure you want to unfollow this user?
                                                    </AlertDialogDescription>
                                                </AlertDialogHeader>
                                                <AlertDialogFooter>
                                                    <AlertDialogCancel>Cancel</AlertDialogCancel>
                                                    <AlertDialogAction onClick={() => handleUnfollow(post.authorUsername)}>
                                                        Unfollow
                                                    </AlertDialogAction>
                                                </AlertDialogFooter>
                                            </AlertDialogContent>
                                        </AlertDialog>
                                    ) : (
                                        <Button
                                            variant="outline"
                                            size="sm"
                                            onClick={() => handleFollow(post.authorUsername)}
                                        >
                                            Follow
                                        </Button>
                                    ))}
                            </div>
                            <p>{post.content}</p>
                            <div className="flex items-center justify-between">
                                <Button
                                    variant="ghost"
                                    size="sm"
                                    onClick={() => handleLike(post.id, post.likedByCurrentUser)}
                                >
                                    {post.likedByCurrentUser ? "❤️" : "🤍"} {post.likeCount}
                                </Button>
                            </div>
                        </CardContent>
                    </Card>
                )
            })}
        </div>
    );
}