import { Button } from "@/components/ui/button";
import { RefreshCwIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

const SAVED = [
  { title: "Specialized Developer", company: "Company not specified", initials: "SD", color: "bg-violet-100 text-violet-700", saved: "3+ months ago" },
  { title: "Senior UX Engineer", company: "Loomis Studio · Remote", initials: "UX", color: "bg-sky-100 text-sky-700", saved: "2 weeks ago" },
];

export function SavedJobsPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/saved-jobs" />
      <main className="flex-1 bg-zinc-50 px-11 py-9">
        <div className="mb-6 flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-zinc-900">Saved Jobs</h1>
            <p className="mt-1.5 text-sm font-medium text-zinc-500">Roles you&apos;ve bookmarked from the job board.</p>
          </div>
          <Button className="gap-2 bg-violet-600 font-bold hover:bg-violet-700">
            <RefreshCwIcon size={14} /> Refresh
          </Button>
        </div>
        <div className="flex flex-col gap-2.5">
          {SAVED.map((job) => (
            <div key={job.title} className="flex items-center justify-between rounded-2xl border border-zinc-200 bg-white px-4.5 py-4">
              <div className="flex items-center gap-3.5">
                <div className={`flex h-10 w-10 items-center justify-center rounded-xl text-[13px] font-extrabold ${job.color}`}>{job.initials}</div>
                <div>
                  <div className="text-[15px] font-bold text-zinc-900">{job.title}</div>
                  <div className="text-[13px] font-medium text-zinc-500">{job.company}</div>
                </div>
              </div>
              <div className="flex items-center gap-4">
                <span className="text-xs font-medium text-zinc-400">{job.saved}</span>
                <Button variant="outline" size="sm" className="font-bold">Delete</Button>
              </div>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
