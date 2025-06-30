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
import { useState } from "react";

export default function Post({
  post,
  handleFollow,
  handleUnfollow,
  handleLike,
  canDelete = false,
  onDelete,
}) {
  const [deleteOpen, setDeleteOpen] = useState(false);

  return (
    <Card key={post.id} className="shadow">
      <CardContent className="p-4 space-y-2">
        <div className="flex justify-between items-center">
          <Link
            to={`/user/${post.authorUsername}`}
            className="font-semibold hover:underline"
          >
            {post.authorUsername}
          </Link>

          {post.followingAuthor !== null && (
            post.followingAuthor ? (
              <AlertDialog>
                <AlertDialogTrigger asChild>
                  <Button variant="ghost" size="sm">
                    Following
                  </Button>
                </AlertDialogTrigger>
                <AlertDialogContent>
                  <AlertDialogHeader>
                    <AlertDialogTitle>
                      Unfollow {post.authorUsername}?
                    </AlertDialogTitle>
                    <AlertDialogDescription>
                      Are you sure you want to unfollow this user?
                    </AlertDialogDescription>
                  </AlertDialogHeader>
                  <AlertDialogFooter>
                    <AlertDialogCancel>Cancel</AlertDialogCancel>
                    <AlertDialogAction onClick={() => handleUnfollow(post.authorUsername)}>
                      Unfollow
                    </AlertDialogAction>
                  </AlertDialogFooter>
                </AlertDialogContent>
              </AlertDialog>
            ) : (
              <Button
                variant="outline"
                size="sm"
                onClick={() => handleFollow(post.authorUsername)}
              >
                Follow
              </Button>
            )
          )}
        </div>

        <p>{post.content}</p>

        <div className="flex items-center justify-between">
          <Button
            variant="ghost"
            size="sm"
            onClick={() => handleLike(post.id, post.likedByCurrentUser)}
          >
            {post.likedByCurrentUser ? "❤️" : "🤍"} {post.likeCount}
          </Button>

          {canDelete && (
            <AlertDialog open={deleteOpen} onOpenChange={setDeleteOpen}>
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
                      onDelete();
                      setDeleteOpen(false);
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
