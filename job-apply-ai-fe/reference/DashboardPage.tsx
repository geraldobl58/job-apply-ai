import { Button } from "@/components/ui/button";
import { AppSidebar } from "./AppSidebar";

const ACTIVITY = [
  { initial: "N", color: "bg-red-100 text-red-700", company: "Netflix", role: "Head of People", match: "95%", status: "Applied", statusClass: "bg-emerald-50 text-emerald-700" },
  { initial: "A", color: "bg-sky-100 text-sky-700", company: "Airbnb", role: "Head of Global HR", match: "91%", status: "Applied", statusClass: "bg-emerald-50 text-emerald-700" },
  { initial: "M", color: "bg-amber-100 text-amber-700", company: "McKesson", role: "HR Manager", match: "90%", status: "Interview", statusClass: "bg-violet-100 text-violet-700" },
  { initial: "M", color: "bg-zinc-100 text-zinc-700", company: "Meta", role: "Operations Manager", match: "87%", status: "Searching", statusClass: "bg-zinc-100 text-zinc-600" },
];

export function DashboardPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/dashboard" />
      <main className="flex-1 bg-zinc-50 px-11 py-9">
        <div className="mb-7 flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-zinc-900">Auto Apply</h1>
            <p className="mt-1.5 text-sm font-medium text-zinc-500">
              Your AI agent is matching and applying on your behalf, around the clock.
            </p>
          </div>
          <Button size="lg" className="bg-violet-600 font-bold hover:bg-violet-700">
            Start Auto-Apply
          </Button>
        </div>

        <div className="mb-6 flex items-center justify-between rounded-2xl bg-gradient-to-br from-[#1c0f3d] via-violet-900 to-violet-700 p-7 text-white">
          <div className="max-w-xl">
            <div className="mb-2 text-[11px] font-bold uppercase tracking-wider text-violet-300">
              Status: Running
            </div>
            <div className="text-2xl font-extrabold leading-snug">Your job hunt, automated.</div>
            <div className="mt-2 text-sm font-medium text-violet-200">
              Scanning 1,200+ new postings this week and applying only where you&apos;re a strong match.
            </div>
          </div>
          <div className="flex gap-7">
            {[["63", "Applied"], ["9", "Interviews"], ["18%", "Reply rate"]].map(([n, l]) => (
              <div key={l}>
                <div className="text-3xl font-extrabold">{n}</div>
                <div className="text-xs font-semibold text-violet-200">{l}</div>
              </div>
            ))}
          </div>
        </div>

        <div className="mb-3 flex items-center justify-between">
          <div className="text-[15px] font-bold text-zinc-900">Recent activity</div>
          <span className="text-sm font-semibold text-violet-600">View all</span>
        </div>

        <div className="overflow-hidden rounded-2xl border border-zinc-200 bg-white">
          <div className="grid grid-cols-[2.4fr_2fr_1fr_1fr] bg-zinc-50 px-5 py-3 text-[11px] font-bold uppercase tracking-wide text-zinc-500">
            <div>Company</div><div>Role</div><div>Match</div><div>Status</div>
          </div>
          {ACTIVITY.map((row) => (
            <div key={row.company + row.role} className="grid grid-cols-[2.4fr_2fr_1fr_1fr] items-center border-t border-zinc-100 px-5 py-3.5">
              <div className="flex items-center gap-2.5 text-sm font-semibold text-zinc-900">
                <div className={`flex h-7 w-7 items-center justify-center rounded-lg text-xs font-extrabold ${row.color}`}>{row.initial}</div>
                {row.company}
              </div>
              <div className="text-sm font-medium text-zinc-700">{row.role}</div>
              <div className="text-sm font-bold text-emerald-600">{row.match}</div>
              <div><span className={`rounded-full px-2.5 py-1 text-[11px] font-bold ${row.statusClass}`}>{row.status}</span></div>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
