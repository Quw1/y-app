import Sidebar from "@/components/Sidebar";
import Feed from "@/components/Feed";
import Trending from "@/components/Trending";
import UserCard from "@/components/UserCard";
import Layout from "./Layout";

export default function HomePage() {

    return (
        <Layout>
            <Feed />
        </Layout>
    );
}