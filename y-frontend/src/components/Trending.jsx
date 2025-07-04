import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import { Card, CardContent } from "@/components/ui/card";
import { Link } from "react-router-dom";
import { User, Heart } from "lucide-react";

export default function Trending() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchTrending = async () => {
      try {
        const res = await api.get("/trending");
        setUsers(res.data);
      } catch (err) {
        console.error("Failed to load trending users", err);
      } finally {
        setLoading(false);
      }
    };

    fetchTrending();

    const intervalId = setInterval(fetchTrending, 30 * 1000); // Fetch every 30 secs to update the trending authors

    return () => clearInterval(intervalId);
  }, []);

  return (
    <Card className="shadow">
      <CardContent className="p-4">
        <h3 className="font-semibold text-lg mb-4">Trending authors</h3>

        {loading ? (
          <p className="text-center text-gray-500">Loading...</p>
        ) : users.length === 0 ? (
          <p className="text-center text-gray-500">No trending users found</p>
        ) : (
          <ul className="space-y-3">
            {users.map((author) => (
              <Link to={`/user/${author.username}`}><li
                key={author.username}
                className="flex justify-between items-center rounded-md p-2 hover:bg-gray-100 transition cursor-pointer"
              >
                <div
                  className="flex items-center gap-3 text-black-600 hover:underline font-medium"
                >
                  <User className="w-5 h-5 text-blue-500" />
                  <div>
                    <div>{author.displayName}</div>
                    <div className="text-xs text-gray-500">@{author.username}</div>
                  </div>
                </div>
                <div className="flex items-center gap-1 text-sm text-gray-600">
                  <Heart className="w-4 h-4 text-red-500" />
                  <span>{author.likeCount}</span>
                </div>
              </li></Link>
            ))}
          </ul>
        )}
      </CardContent>
    </Card>
  );
}
