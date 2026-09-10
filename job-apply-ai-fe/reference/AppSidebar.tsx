import Link from "next/link";
import {
  BookOpenIcon,
  BriefcaseIcon,
  FileTextIcon,
  HeadphonesIcon,
  LayoutGridIcon,
  MessageCircleIcon,
  PenLineIcon,
  SearchIcon,
  SlidersHorizontalIcon,
  BookmarkIcon,
} from "lucide-react";

type NavLink = { title: string; href: string; icon: React.ReactNode };

const AUTO_APPLY: NavLink[] = [
  { title: "Dashboard", href: "/dashboard", icon: <BriefcaseIcon size={16} /> },
  { title: "Job Search", href: "/search", icon: <SearchIcon size={16} /> },
  { title: "Saved Jobs", href: "/saved-jobs", icon: <BookmarkIcon size={16} /> },
  { title: "Answer Library", href: "/answers", icon: <BookOpenIcon size={16} /> },
  { title: "Preferences", href: "/preferences", icon: <SlidersHorizontalIcon size={16} /> },
];

const DOCUMENTS: NavLink[] = [
  { title: "Job Hub", href: "/applications", icon: <LayoutGridIcon size={16} /> },
  { title: "Resumes", href: "/resumes", icon: <FileTextIcon size={16} /> },
  { title: "Cover Letters", href: "/cover-letters", icon: <PenLineIcon size={16} /> },
];

const INTERVIEW: NavLink[] = [
  { title: "Interview Buddy", href: "/interview-buddy", icon: <HeadphonesIcon size={16} /> },
  { title: "Mock Interviews", href: "/mock-interviews", icon: <MessageCircleIcon size={16} /> },
];

function NavGroup({ label, links, activeHref }: { label: string; links: NavLink[]; activeHref: string }) {
  return (
    <div className="mb-1">
      <div className="px-3 pb-2 pt-4 text-[11px] font-bold uppercase tracking-wider text-zinc-500">
        {label}
      </div>
      <nav className="grid gap-1">
        {links.map((link) => {
          const active = link.href === activeHref;
          return (
            <Link
              key={link.href}
              href={link.href}
              className={
                active
                  ? "flex items-center gap-2.5 rounded-lg bg-violet-600 px-3 py-2.5 text-sm font-semibold text-white"
                  : "flex items-center gap-2.5 rounded-lg px-3 py-2.5 text-sm font-medium text-zinc-400 hover:bg-white/5 hover:text-zinc-200"
              }
            >
              {link.icon}
              {link.title}
            </Link>
          );
        })}
      </nav>
    </div>
  );
}

/** Reference implementation — replace src/components/app-sidebar.tsx.
 *  `activeHref` should come from `usePathname()` in the real app. */
export function AppSidebar({ activeHref = "/dashboard" }: { activeHref?: string }) {
  return (
    <aside className="flex h-full w-[272px] flex-none flex-col bg-zinc-950 px-4 py-6">
      <div className="mb-4 flex items-center gap-2 px-2">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="#a78bfa">
          <path d="M12 2L14.5 9.5L22 12L14.5 14.5L12 22L9.5 14.5L2 12L9.5 9.5L12 2Z" />
        </svg>
        <span className="text-lg font-extrabold text-white">aiApply</span>
      </div>

      <NavGroup label="Auto Apply" links={AUTO_APPLY} activeHref={activeHref} />
      <NavGroup label="Documents" links={DOCUMENTS} activeHref={activeHref} />
      <NavGroup label="Interview" links={INTERVIEW} activeHref={activeHref} />

      <div className="mt-auto flex items-center gap-2.5 border-t border-white/10 pt-4">
        <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-violet-400 to-violet-700 text-xs font-bold text-white">
          GB
        </div>
        <span className="flex-1 truncate text-sm font-semibold text-white">Geraldo Barbosa</span>
        <span className="rounded-full bg-white/10 px-2 py-0.5 text-[10px] font-semibold text-zinc-400">
          Free
        </span>
      </div>
    </aside>
  );
}
