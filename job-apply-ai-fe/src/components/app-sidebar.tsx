"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  CalendarClockIcon,
  EditIcon,
  HeadphonesIcon,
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
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
} from "@/components/ui/sidebar";
import { Logo } from "./logo";

type NavLink = { title: string; href: string; icon: React.ReactNode };

const AUTO_APPLY: NavLink[] = [
  { title: "Dashboard", href: "/dashboard", icon: <LayoutDashboardIcon size={16} /> },
  { title: "Perfil", href: "/dashboard/profile", icon: <UserIcon size={16} /> },
  { title: "Pesquisar", href: "/dashboard/search", icon: <SearchIcon size={16} /> },
  { title: "Vagas Salvas", href: "/dashboard/saved-jobs", icon: <CalendarClockIcon size={16} /> },
  { title: "Preferências", href: "/dashboard/preferences", icon: <SettingsIcon size={16} /> },
];

const DOCUMENTS: NavLink[] = [
  { title: "Aplicações", href: "/dashboard/applications", icon: <TargetIcon size={16} /> },
  { title: "Currículos", href: "/dashboard/resumes", icon: <PaperclipIcon size={16} /> },
  { title: "Cover Letters", href: "/dashboard/cover-letters", icon: <EditIcon size={16} /> },
];

const INTERVIEW: NavLink[] = [
  {
    title: "Mock Interviews",
    href: "/dashboard/mock-interviews",
    icon: <HeadphonesIcon size={16} />,
  },
];

function NavGroup({
  label,
  links,
  pathname,
}: {
  label: string;
  links: NavLink[];
  pathname: string;
}) {
  return (
    <SidebarGroup>
      <SidebarGroupLabel>{label}</SidebarGroupLabel>
      <SidebarGroupContent>
        <SidebarMenu>
          {links.map((link) => (
            <SidebarMenuItem key={link.href}>
              <SidebarMenuButton asChild isActive={link.href === pathname}>
                <Link href={link.href}>
                  {link.icon}
                  <span>{link.title}</span>
                </Link>
              </SidebarMenuButton>
            </SidebarMenuItem>
          ))}
        </SidebarMenu>
      </SidebarGroupContent>
    </SidebarGroup>
  );
}

export function AppSidebar() {
  const pathname = usePathname();

  return (
    <Sidebar>
      <SidebarHeader>
        <Logo />
      </SidebarHeader>
      <SidebarContent>
        <NavGroup label="Auto Apply" links={AUTO_APPLY} pathname={pathname} />
        <NavGroup label="Documentos" links={DOCUMENTS} pathname={pathname} />
        <NavGroup label="Entrevista" links={INTERVIEW} pathname={pathname} />
      </SidebarContent>
      <SidebarFooter />
    </Sidebar>
  );
}
