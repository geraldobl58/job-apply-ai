import Link from "next/link";
import {
  CalendarClockIcon,
  CameraIcon,
  EditIcon,
  LayoutDashboardIcon,
  PaperclipIcon,
  SearchIcon,
  SettingsIcon,
  TargetIcon,
  UserIcon,
} from "lucide-react";

import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarHeader,
} from "@/components/ui/sidebar";
import { Logo } from "./logo";

const LINKS = [
  {
    title: "Dashboard",
    href: "/dashboard",
    icon: <LayoutDashboardIcon size="16" />,
  },
  {
    title: "Perfil",
    href: "/dashboard/profile",
    icon: <UserIcon size="16" />,
  },
  {
    title: "Pesquisar",
    href: "/dashboard/search",
    icon: <SearchIcon size="16" />,
  },
  {
    title: "Vagas Salvas",
    href: "/dashboard/saved-jobs",
    icon: <CalendarClockIcon size="16" />,
  },
  {
    title: "Aplicações",
    href: "/applications",
    icon: <TargetIcon size="16" />,
  },
  {
    title: "Currículos",
    href: "/resumes",
    icon: <PaperclipIcon size="16" />,
  },
  {
    title: "Cover Letters",
    href: "/cover-letters",
    icon: <EditIcon size="16" />,
  },
  {
    title: "Mock Interviews",
    href: "/mock-interviews",
    icon: <CameraIcon size="16" />,
  },
  {
    title: "Preferencias",
    href: "/preferences",
    icon: <SettingsIcon size="16" />,
  },
];

export function AppSidebar() {
  return (
    <Sidebar>
      <SidebarHeader />
      <SidebarContent>
        <Logo />
        <nav className="grid gap-1 p-4">
          {LINKS.map((link) => (
            <Link
              key={link.href}
              href={link.href}
              className="flex items-center text-xs font-bold gap-4 mb-4 rounded-lg bg-muted px-3 py-2 text-muted-foreground hover:bg-accent hover:text-accent-foreground"
            >
              {link.icon}
              {link.title}
            </Link>
          ))}
        </nav>
      </SidebarContent>
      <SidebarFooter />
    </Sidebar>
  );
}
