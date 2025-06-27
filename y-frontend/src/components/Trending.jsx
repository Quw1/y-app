import { Card, CardContent } from "@/components/ui/card";

export default function Trending() {
  return (
    <Card className="shadow">
      <CardContent className="p-4">
        <h3 className="font-semibold text-lg mb-2">Trending</h3>
        <ul className="space-y-1">
            <li className="text-blue-600 hover:underline cursor-pointer">
              Topics here
            </li>
        </ul>
      </CardContent>
    </Card>
  );
}