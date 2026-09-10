# React reference files — aiApply redesign

Reference-only `.tsx` files matching the shadcn/ui + Next.js conventions found in `job-apply-ai-fe`
(components.json: style `radix-maia`, Tailwind v4 tokens in `globals.css`, `@/components/ui/*` aliases,
`lucide-react` icons). These are **not wired into your app** — copy the JSX/structure into your real
routes and swap in your data hooks.

## Before using these

Your current `globals.css` primary token is a near-black neutral:

```css
--primary: oklch(0.212 0.019 322.12);
```

Swap it (and `--sidebar-primary`) for a violet to match the redesign:

```css
--primary: oklch(0.52 0.24 293);         /* ~ violet-600 */
--primary-foreground: oklch(0.98 0 0);
--sidebar: oklch(0.16 0.02 300);          /* near-black sidebar */
--sidebar-foreground: oklch(0.7 0.01 300);
--sidebar-primary: oklch(0.52 0.24 293);
--sidebar-primary-foreground: oklch(0.98 0 0);
--sidebar-accent: oklch(0.52 0.24 293 / 0.15);
--sidebar-accent-foreground: oklch(0.9 0.02 293);
```

Font used in the mockups: **Plus Jakarta Sans** (swap for your `--font-sans`).

## Files

- `AppSidebar.tsx` — dark violet sidebar, replaces `src/components/app-sidebar.tsx`
- `DashboardPage.tsx` — Auto Apply hub
- `JobSearchPage.tsx` — search + job detail panel
- `SavedJobsPage.tsx`
- `JobHubPage.tsx` — kanban-style application tracker (new IA vs. the flat list)
- `PreferencesPage.tsx`
- `ResumesPage.tsx`
- `CoverLettersPage.tsx` — library grid
- `CoverLetterEditorPage.tsx` — split view + AI Edit panel
- `MockInterviewsPage.tsx` — list + create dialog
- `InterviewBuddyPage.tsx`
