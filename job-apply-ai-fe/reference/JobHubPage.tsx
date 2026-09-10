import { SearchIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

type Card = { title: string; company: string; tags: string[]; lifted?: boolean };
type Column = { label: string; dot: string; cards: Card[] };

const COLUMNS: Column[] = [
  {
    label: "Interested", dot: "bg-zinc-400",
    cards: [
      { title: "Specialized Developer", company: "Company not specified", tags: ["ReactJS", "NextJS"] },
      { title: "Senior UX Engineer", company: "Loomis Studio", tags: ["Figma", "CSS3"] },
    ],
  },
  {
    label: "Applied", dot: "bg-sky-500",
    cards: [
      { title: "Head of People", company: "Netflix", tags: ["HR", "People Ops"], lifted: true },
      { title: "Head of Global HR", company: "Airbnb", tags: ["Talent"] },
      { title: "Operations Manager", company: "Meta", tags: ["Ops"] },
    ],
  },
  {
    label: "Interview", dot: "bg-amber-500",
    cards: [{ title: "HR Manager", company: "McKesson", tags: ["Final round"] }],
  },
  { label: "Offer", dot: "bg-emerald-500", cards: [] },
];

/** New IA: kanban tracker replaces the flat "Application Kits" list. Drag & drop
 *  can be wired with dnd-kit; `lifted` shows the visual state for a dragged card. */
export function JobHubPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/applications" />
      <main className="flex-1 bg-zinc-50 px-11 py-9">
        <div className="mb-5 flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-zinc-900">Job Hub</h1>
            <p className="mt-1.5 text-sm font-medium text-zinc-500">Track every application from first interest to offer.</p>
          </div>
          <div className="flex w-72 items-center gap-2.5 rounded-xl border border-zinc-200 bg-white px-4 py-2.5">
            <SearchIcon size={15} className="text-zinc-400" />
            <span className="text-[13px] font-medium text-zinc-400">Search company or role</span>
          </div>
        </div>

        <div className="grid grid-cols-4 gap-4">
          {COLUMNS.map((col) => (
            <div key={col.label} className="flex flex-col gap-2.5">
              <div className="flex items-center gap-2 px-1">
                <span className={`h-2 w-2 rounded-full ${col.dot}`} />
                <span className="text-[13px] font-bold text-zinc-700">{col.label}</span>
                <span className="rounded-full bg-zinc-100 px-1.5 py-0.5 text-[11px] font-bold text-zinc-400">{col.cards.length}</span>
              </div>
              {col.cards.map((card) => (
                <div
                  key={card.title}
                  className={`rounded-xl border border-zinc-200 bg-white p-3.5 ${card.lifted ? "-rotate-1 shadow-lg" : ""}`}
                >
                  <div className="mb-1 text-sm font-bold text-zinc-900">{card.title}</div>
                  <div className="mb-2.5 text-xs font-medium text-zinc-500">{card.company}</div>
                  <div className="flex flex-wrap gap-1.5">
                    {card.tags.map((t) => (
                      <span key={t} className="rounded-full bg-zinc-100 px-2 py-0.5 text-[10px] font-bold text-zinc-600">{t}</span>
                    ))}
                  </div>
                </div>
              ))}
              {col.cards.length === 0 && (
                <div className="rounded-xl border-[1.5px] border-dashed border-zinc-200 p-6 text-center text-xs font-semibold text-zinc-400">
                  Drop a card here once you land an offer
                </div>
              )}
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
