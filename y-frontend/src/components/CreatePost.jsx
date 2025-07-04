import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { useState } from "react";
import { api } from "@/lib/api";

export default function CreatePost({onPostCreated}) {
    const [content, setContent] = useState('');
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!content.trim()) return;
        setLoading(true);

        api.post('/posts', { content: content })
            .then((res) => {
                console.log(res);
                setLoading(false);
                onPostCreated?.();
                setContent('');
            }).catch((err) => {
                console.error("Failed to create a post:", err);
                setLoading(false);
            });
    }

    return (
        <section aria-label="Create a new post">
            <form onSubmit={handleSubmit}>
                <Card className="shadow">
                    <CardContent className="p-4 space-y-2">
                        <label htmlFor="post-content" className="block mb-2 text-sm font-semibold pl-1">
                            What's happening and whY?
                        </label>
                        <Textarea
                            id="post-content"
                            placeholder="Tell the world"
                            value={content}
                            onChange={(e) => setContent(e.target.value)}
                            disabled={loading}
                        />
                        <div className="text-right">
                            <Button type="submit" disabled={loading}>
                                {loading ? "Posting..." : "Post"}
                            </Button>
                        </div>
                    </CardContent>
                </Card>
            </form>
        </section>
    );
}