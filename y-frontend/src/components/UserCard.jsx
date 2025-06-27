import { Card, CardContent } from "@/components/ui/card";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { useAuth } from "@/hooks/useAuth";
import { DropdownMenu, DropdownMenuContent, DropdownMenuGroup, DropdownMenuItem, DropdownMenuLabel, DropdownMenuSeparator, DropdownMenuTrigger } from "@/components/ui/dropdown-menu";
import { MoreVertical } from "lucide-react";
import { Button } from "@/components/ui/button";

export default function UserCard() {
  const { user, logout } = useAuth();
  return (
    <Card className="shadow">
      <CardContent className="p-4 flex items-center gap-4">
        <Avatar>
          {/* https://github.com/LasseRafn/ui-avatars */}
          <AvatarImage
            src={`https://ui-avatars.com/api/?name=${(user.displayName || user.username).replace(' ', '+')}`}
          />
          <AvatarFallback>{(user.displayName || user.username).slice(0, 2).toUpperCase()}</AvatarFallback>
        </Avatar>
        <div className="flex-1">
          <h4 className="font-semibold">{user.displayName}</h4>
          <p className="text-sm text-gray-500">@{user.username}</p>
        </div>
        
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="sm" aria-label="Open menu">
              <MoreVertical className="h-5 w-5" />
            </Button>
          </DropdownMenuTrigger>

          <DropdownMenuContent
            className="w-(--radix-dropdown-menu-trigger-width) min-w-50 rounded-lg"
            side="bottom"
            align="end"
            sideOffset={30}
          > 
            <DropdownMenuItem onClick={logout}>
              Log out
            </DropdownMenuItem>
          </DropdownMenuContent>

        </DropdownMenu>
          
      </CardContent>
    </Card>
  );
}