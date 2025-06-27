import Sidebar from "@/components/Sidebar";
import Feed from "@/components/Feed";
import Trending from "@/components/Trending";
import UserCard from "@/components/UserCard";

export default function HomePage() {

    return (
        <div className="grid grid-cols-1 md:grid-cols-[250px_1fr_300px] min-h-screen bg-gray-50">
            <Sidebar />
            <main className="p-4 space-y-4">
                <Feed />
            </main>
            <aside className="p-4 hidden md:block space-y-4">
                <UserCard />
                <Trending />
            </aside>
        </div>
    );
}