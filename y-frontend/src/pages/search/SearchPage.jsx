import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import { Input } from "@/components/ui/input";
import { Card, CardContent } from "@/components/ui/card";
import { Avatar, AvatarImage, AvatarFallback } from "@/components/ui/avatar";
import { Link } from "react-router-dom";
import FollowButton from "@/components/FollowButton";
import { usePostHandlers } from "@/hooks/usePostHandlers";

export default function SearchPage() {
  const [query, setQuery] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);

  const { handleFollow, handleUnfollow } = usePostHandlers(() => {
    handleSearch(query);
  });

  const handleSearch = async (query) => {
    try {
      const res = await api.get(`/search?q=${encodeURIComponent(query)}`);
      setResults(res.data);
    } catch (err) {
      console.error("Search failed:", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    setResults([]);
    if (!query.trim()) {
      setLoading(false);
      return;
    }

    setLoading(true);

    const timeout = setTimeout(() => {
      handleSearch(query).then(() => setLoading(false));
    }, 300);

    return () => clearTimeout(timeout);
  }, [query]);

  return (
    <div className="max-w-2xl mx-auto px-4 py-6 space-y-6">
      <Input
        type="text"
        placeholder="Search for users..."
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        className="w-full"
      />

      {loading && <p>Searching...</p>}

      {!loading && results.length === 0 && query && (
        <p className="text-sm text-gray-500">No users found.</p>
      )}

      <div className="space-y-4">
        {results.map((user) => (
          <Card key={user.username} className="shadow">
            <CardContent className="p-4 flex items-center justify-between">
              <div className="flex items-center gap-4">
                <Avatar>
                  <AvatarImage
                    src={`https://ui-avatars.com/api/?name=${user.displayName?.replace(/ /g, "+") || user.username}`}
                  />
                  <AvatarFallback>{user.username.slice(0, 2).toUpperCase()}</AvatarFallback>
                </Avatar>
                <div>
                  <Link to={`/user/${user.username}`} className="font-semibold hover:underline">
                    {user.displayName || user.username}
                  </Link>
                  <p className="text-sm text-gray-500">@{user.username}</p>
                </div>
              </div>

              {user.isFollowing !== null && (
                <FollowButton
                  username={user.username}
                  following={user.isFollowing}
                  onFollow={handleFollow}
                  onUnfollow={handleUnfollow}
                />
              )}
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}
