import {
  Card,
  CardContent,
} from "@/components/ui/card";
import {
  Button,
} from "@/components/ui/button";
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
import { Link } from "react-router-dom";
import FollowButton from "./FollowButton";
import { useAuth } from "@/hooks/useAuth";
import { Heart } from "lucide-react";

export default function Post({
  post,
  handleFollow,
  handleLike,
  onDelete,
}) {
  const { user } = useAuth();

  const formatDateTime = (timestamp) => {
    const date = new Date(timestamp);
    const now = new Date();
    const diff = (now - date) / 1000; // diff in secs

    if (diff < 60) return `${Math.floor(diff)} sec ago`;
    if (diff < 3600) return `${Math.floor(diff / 60)} min ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)} hr ago`;

    return date.toLocaleDateString(undefined, {
      year: "numeric",
      month: "short",
      day: "numeric",
    });
  }

  return (
    <Card key={post.id} className="shadow">
      <CardContent className="pr-4 space-y-2">
        <div className="flex justify-between items-center">
          <div>
            <Link
              to={`/user/${post.authorUsername}`}
              className="font-semibold hover:underline"
            >
              {post.authorUsername}
            </Link>
            <p className="text-xs text-gray-500">
              {formatDateTime(post.createdAt)}
            </p>
          </div>

          {post.followingAuthor !== null && (
            <FollowButton
              username={post.authorUsername}
              following={post.followingAuthor}
              handleFollow={handleFollow}
            />
          )}
        </div>

        <p>{post.content}</p>

        <div className="flex items-center justify-between">
          <Button
            variant="ghost"
            size="sm"
            onClick={() => handleLike(post.id, post.likedByCurrentUser)}
            disabled={user?.username === post.authorUsername}
            className="flex items-center gap-1"
          >
            {post.likedByCurrentUser ? (
              <Heart className="w-4 h-4 fill-red-500 text-red-500" />
            ) : (
              <Heart className="w-4 h-4" />
            )}
            <span>{post.likeCount}</span>
          </Button>

          {onDelete && (
            <AlertDialog>
              <AlertDialogTrigger asChild>
                <Button variant="destructive" size="sm">
                  Delete
                </Button>
              </AlertDialogTrigger>
              <AlertDialogContent>
                <AlertDialogHeader>
                  <AlertDialogTitle>Delete this post?</AlertDialogTitle>
                  <AlertDialogDescription>
                    This action cannot be undone.
                  </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                  <AlertDialogCancel>Cancel</AlertDialogCancel>
                  <AlertDialogAction
                    onClick={() => {
                      onDelete(post.id);
                    }}
                  >
                    Delete
                  </AlertDialogAction>
                </AlertDialogFooter>
              </AlertDialogContent>
            </AlertDialog>
          )}
        </div>
      </CardContent>
    </Card>
  );
}
