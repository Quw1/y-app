import Sidebar from "@/components/Sidebar";
import Feed from "@/components/Feed";
import Trending from "@/components/Trending";
import UserCard from "@/components/UserCard";
import Layout from "./Layout";
import { api } from "@/lib/api";

export default function HomePage() {
    const loadPersonalFeed = async () => {
        const res = await api.get("/posts/feed");
        return res.data;
    };
    return (
        <Feed loadPostsFunc={loadPersonalFeed} allowCreate />
    );
}