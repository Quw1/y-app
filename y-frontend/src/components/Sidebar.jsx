/* eslint-disable no-unused-vars */
"use client";

import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import { Button } from "@/components/ui/button";
import { Home, User, Bell, Settings, Menu } from "lucide-react";
import { useState } from "react";
import UserCard from "@/components/UserCard"
import { useAuth } from "@/hooks/useAuth";
import { Link, NavLink } from "react-router-dom";

const navItems = [
  { icon: Home, label: "Home", href: "/" },
  { icon: User, label: "🚧 Profile", href: "/profile" },
  { icon: Bell, label: "🚧 Notifications", href: "/notifications" },
  { icon: Settings, label: "🚧 Settings", href: "/settings" },
];

export default function Sidebar() {
  const [open, setOpen] = useState(false);

  const NavContent = () => (

    <nav aria-label="Main navigation">
      <ul className="space-y-2 mt-6">
        {navItems.map(({ icon: Icon, label, href }) => (
          <li key={label}>
            <NavLink
              to={href}
              className={({ isActive }) =>
                `flex w-full items-center text-base font-normal justify-start gap-2 px-3 py-2 rounded-md ${isActive
                  ? "bg-primary text-primary-foreground"
                  : "text-muted-foreground hover:bg-muted hover:text-foreground"
                }`
              }
            >
              <Icon className="h-5 w-5" />
              {label}
            </NavLink>
          </li>
        ))}
      </ul>
    </nav>
  );

  return (
    <>
      {/* Mobile */}
      <div className="md:hidden p-4">
        <Sheet open={open} onOpenChange={setOpen}>
          <SheetTrigger asChild>
            <Button variant="outline" size="icon">
              <Menu className="h-5 w-5" />
            </Button>
          </SheetTrigger>
          <SheetContent side="left" className="w-64 p-6 flex flex-col justify-between">
            <div>
              <SheetTitle className="text-xl font-bold mb-6">whY</SheetTitle>
              <SheetDescription hidden>Mobile navigation</SheetDescription>
              <NavContent />
            </div>
            <UserCard />
          </SheetContent>
        </Sheet>
      </div>

      {/* Desktop */}
      <aside className="hidden md:flex flex-col w-64 h-screen border-r bg-background p-6 sticky top-0">
  <h2 className="text-2xl font-semibold mb-8">whY</h2>

  <nav className="flex-grow overflow-y-auto">
    <NavContent />
  </nav>

  <div className="mt-auto">
    <UserCard />
  </div>
</aside>
    </>
  );
}
