// import { useEffect, useState } from "react";
// import { api } from "@/lib/api";
// import { Avatar, AvatarImage, AvatarFallback } from "@/components/ui/avatar";
// import { Card, CardContent } from "@/components/ui/card";
// import { usePostHandlers } from "@/hooks/usePostHandlers";
// import { useAuth } from "@/hooks/useAuth";
// import Post from "@/components/Post";
// import CreatePost from "@/components/CreatePost";
// import { toast } from "sonner";
// import PostSkeletons from "@/components/PostSkeletons";
// import { Heading1 } from "lucide-react";

// export default function CurrentUserProfile() {
//   const { user, authReady } = useAuth();
//   const [profile, setProfile] = useState(null);
//   const [posts, setPosts] = useState([]);
//   const [loadingProfile, setLoadingProfile] = useState(true);
//   const [loadingPosts, setLoadingPosts] = useState(true);

//   const loadProfile = async () => {
//     try {
//       const res = await api.get(`/users/${user.username}`);
//       setProfile(res.data);
//     } catch (err) {
//       console.error("Failed to load profile:", err);
//     } finally {
//       setLoadingProfile(false);
//     }
//   };

//   const loadPosts = async () => {
//     try {
//       const res = await api.get(`/users/${user.username}/posts`);
//       setPosts(res.data);
//     } catch (err) {
//       console.error("Failed to load posts:", err);
//       toast.error("Failed to load posts", {
//         description: err.message,
//       });
//     } finally {
//       setLoadingPosts(false);
//     }
//   };

//   const { handleFollow, handleLike, handleDelete } = usePostHandlers(loadPosts);

//   useEffect(() => {
//     if (user?.username && authReady) {
//       loadProfile();
//       loadPosts();
//     }
//   }, [user?.username, authReady]);

//   if (loadingProfile) return <p>Loading...</p>;
//   if (!profile) return <p>User not found</p>;

//   return (
//     <div className="space-y-6">
//       <div className="relative h-40 bg-gray-200">
//         <img
//           src={profile.bannerUrl || "https://picsum.photos/1200/300"}
//           alt="Profile banner"
//           className="object-cover w-full h-full"
//         />
//         <div className="absolute -bottom-12 left-4">
//           <Avatar className="w-24 h-24 border-4 border-white">
//             <AvatarImage
//               src={`https://ui-avatars.com/api/?name=${(profile.displayName || profile.username).replace(' ', '+')}`}
//               alt={profile.displayName}
//             />
//             <AvatarFallback>{profile.username[0]}</AvatarFallback>
//           </Avatar>
//         </div>
//       </div>

//       <div className="pt-16 px-4">
//         <h1 className="text-2xl font-bold">{profile.displayName}</h1>
//         <p className="text-gray-500">@{profile.username}</p>
//       </div>

//       <div className="px-4">
//         <CreatePost onPostCreated={loadPosts} />
//       </div>

//       <div className="px-4 space-y-4">
//         {loadingPosts ? (
//           <PostSkeletons/>
//         ) :
//           (
//             posts.map((post) => (
//               <Post
//                 key={post.id}
//                 post={post}
//                 handleFollow={handleFollow}
//                 handleLike={handleLike}
//                 onDelete={handleDelete}
//               />
//             )
//             )
//           )}
//       </div>
//     </div>
//   );
// }
