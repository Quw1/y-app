import { useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import { Card, CardContent } from "@/components/ui/card";
import { Avatar, AvatarImage, AvatarFallback } from "@/components/ui/avatar";
import { usePostHandlers } from "@/hooks/usePostHandlers";
import Post from "@/components/Post";
import FollowButton from "@/components/FollowButton";
import { useAuth } from "@/hooks/useAuth";
import PostSkeletons from "@/components/PostSkeletons";
import { Skeleton } from "@/components/ui/skeleton";

export default function UserProfile() {
    const { username } = useParams();
    const [profile, setProfile] = useState(null);
    const [posts, setPosts] = useState([]);
    const [loadingProfile, setLoadingProfile] = useState(true);
    const [loadingPosts, setLoadingPosts] = useState(true);
    const [bannerLoading, setBannerLoading] = useState(true);

    const { user, authReady } = useAuth();

    const loadProfile = async () => {
        try {
            const res = await api.get(`/users/${username !== undefined ? username : user.username}`);
            console.log(res);
            setProfile(res.data);
        } catch (err) {
            console.error("Failed to load profile:", err);
        } finally {
            setLoadingProfile(false);
        }
    };

    const loadPosts = async () => {
        try {
            const postsRes = await api.get(`/users/${username !== undefined ? username : user.username}/posts`);
            setPosts(postsRes.data);
        } catch (err) {
            console.error("Failed to load profile:", err);
        } finally {
            setLoadingPosts(false);
        }
    };

    const { handleFollow, handleLike, } = usePostHandlers(() => {
        loadProfile();
        loadPosts();
    });

    useEffect(() => {
        if (user?.username && authReady) {
            loadProfile();
            loadPosts();
        }
    }, [username, user?.username, authReady]);


    // Pseudo random for profile banners
    const uuidToNumber = (uuid, max = 100) => {
        let hash = 0;
        for (let i = 0; i < uuid.length; i++) {
            hash = (hash << 5) - hash + uuid.charCodeAt(i);
            hash |= 0;
        }
        return Math.abs(hash) % max;
    }

    if (profile || loadingProfile) return (
        <div className="space-y-6">
            <div className="relative h-[200px]">
                {!loadingProfile && <img
                    src={profile?.bannerUrl || `https://picsum.photos/id/${uuidToNumber(profile?.username)}/1200/300`}
                    alt="Profile banner"
                    className={`object-cover w-full h-${bannerLoading ? '0' : 'full'} rounded-xl`}
                    onLoad={() => setBannerLoading(false)}
                />}
                {bannerLoading && <Skeleton className="h-[200px] w-full rounded-xl bg-black/5" />}
                <div className="absolute -bottom-12 left-4">
                    {loadingProfile ? <Skeleton className="h-24 w-24 rounded-full bg-black/5" /> :
                        <Avatar className="w-24 h-24 border-4 border-white">
                            <AvatarImage
                                src={`https://ui-avatars.com/api/?name=${(profile.displayName || profile.username).replace(' ', '+')}`}
                                alt={profile.displayName}
                            />
                            <AvatarFallback>{profile.username[0]}</AvatarFallback>
                        </Avatar>}
                </div>
            </div>

            <div className="pt-16 px-4 flex items-center gap-4">
                {loadingProfile ?
                    <div>
                        <h1 className="text-2xl font-bold">‎</h1>
                        <p className="text-gray-500">‎</p>
                    </div>
                    : <div>
                        <h1 className="text-2xl font-bold">{profile.displayName}</h1>
                        <p className="text-gray-500">@{profile.username}</p>
                    </div>}

                {!loadingProfile && user.username !== profile.username && (
                    <FollowButton
                        username={profile.username}
                        following={profile.isFollowing}
                        handleFollow={handleFollow}
                    />
                )}
            </div>

            <div className="px-4 space-y-4">
                {loadingPosts ? (
                    <PostSkeletons />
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
        </div>
    );
    return <p>User not found</p>;
}
