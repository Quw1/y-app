import { Skeleton } from "./ui/skeleton";

export default function PostSkeletons() {
    return (
        <div className="space-y-4">
            {[...Array(3)].map((_, i) => (
                <div key={i} className="p-4 border rounded-2xl shadow-sm space-y-4">
                    <div className="flex justify-between items-center">
                        <Skeleton className="h-4 w-32 rounded-md" />
                        <Skeleton className="h-8 w-20 rounded-xl" />
                    </div>
                    <Skeleton className="h-4 w-full rounded-md" />
                    <Skeleton className="h-4 w-5/6 rounded-md" />
                    <Skeleton className="h-8 w-24 rounded-xl" />
                </div>
            ))}
        </div>
    );
}
