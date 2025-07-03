import Feed from "@/components/Feed";
import { api } from "@/lib/api";
import Layout from "@/pages/Layout";

export default function DiscoverPage() {
    const loadPersonalFeed = async () => {
        const res = await api.get("/posts/discover");
        return res.data;
    };
    return (
        <Feed loadPostsFunc={loadPersonalFeed} allowCreate />
    );
}