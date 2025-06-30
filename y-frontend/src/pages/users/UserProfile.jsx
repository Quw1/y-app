import { useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import { Card, CardContent } from "@/components/ui/card";
import { Avatar, AvatarImage, AvatarFallback } from "@/components/ui/avatar";
import { usePostHandlers } from "@/hooks/usePostHandlers";
import Post from "@/components/Post";
import FollowButton from "@/components/FollowButton";
import { useAuth } from "@/hooks/useAuth";

export default function UserProfile() {
    const { username } = useParams();
    const [profile, setProfile] = useState(null);
    const [posts, setPosts] = useState([]);
    const [loading, setLoading] = useState(true);

    const { user } = useAuth();

    const loadProfile = async () => {
        try {
            const res = await api.get(`/users/${username}`);
            setProfile(res.data);
        } catch (err) {
            console.error("Failed to load profile:", err);
        } finally {
            setLoading(false);
        }
    };

    const loadPosts = async () => {
        try {
            const postsRes = await api.get(`/users/${username}/posts`);
            setPosts(postsRes.data);
        } catch (err) {
            console.error("Failed to load profile:", err);
        } finally {
            setLoading(false);
        }
    };

    const { handleFollow, handleUnfollow, handleLike } = usePostHandlers(loadPosts);

    useEffect(() => {
        loadProfile();
        loadPosts();
    }, [username]);

    if (loading) return <p>Loading...</p>;
    if (!profile) return <p>User not found</p>;

    return (
        <div className="space-y-6">
            <div className="relative h-40 bg-gray-200">
                <img
                    src={profile.bannerUrl || "https://picsum.photos/1200/300"}
                    alt="Profile banner"
                    className="object-cover w-full h-full"
                />
                <div className="absolute -bottom-12 left-4">
                    <Avatar className="w-24 h-24 border-4 border-white">
                        <AvatarImage
                            src={`https://ui-avatars.com/api/?name=${(profile.displayName || profile.username).replace(/ /g, '+')}`}
                            alt={profile.displayName}
                        />
                        <AvatarFallback>{profile.username[0]}</AvatarFallback>
                    </Avatar>
                </div>
            </div>

            <div className="pt-16 px-4 flex items-center gap-4">
                <div>
                    <h1 className="text-2xl font-bold">{profile.displayName}</h1>
                    <p className="text-gray-500">@{profile.username}</p>
                </div>

                {/* Follow button: hide if viewing own profile */}
                {user.username !== profile.username && (
                    <FollowButton
                        username={profile.username}
                        following={false}
                        onFollow={handleFollow}
                        onUnfollow={handleUnfollow}
                    />
                )}
            </div>

            <div className="px-4 space-y-4">
                {posts.map((post) => (
                    <Post
                        key={post.id}
                        post={post}
                        handleFollow={handleFollow}
                        handleUnfollow={handleUnfollow}
                        handleLike={handleLike}
                    />
                ))}
            </div>
        </div>
    );
}
