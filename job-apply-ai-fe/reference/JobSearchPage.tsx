import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { SearchIcon, MapPinIcon, XIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

const JOBS = [
  { company: "Focus Group", initials: "FG", color: "bg-zinc-100 text-zinc-700", role: "Front-End Developer", posted: "20 hours ago", selected: true },
  { company: "Vodafone", initials: "VF", color: "bg-red-100 text-red-700", role: "Front-End Developer", posted: "1 day ago" },
  { company: "Booz Allen Hamilton", initials: "BA", color: "bg-sky-100 text-sky-700", role: "Front End Developer", posted: "5 days ago" },
  { company: "Playtech", initials: "PT", color: "bg-amber-100 text-amber-700", role: "Front End Developer", posted: "1 week ago" },
];

export function JobSearchPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/search" />
      <main className="flex flex-1 gap-6 bg-zinc-50 px-11 py-9">
        <div className="min-w-0 flex-1">
          <h1 className="text-2xl font-extrabold text-zinc-900">Search Jobs</h1>
          <p className="mb-5 mt-1.5 text-sm font-medium text-zinc-500">
            Scanning 1M+ postings a month. Auto-Apply covers far more than what&apos;s shown here.
          </p>

          <div className="mb-3.5 flex gap-2.5">
            <div className="relative flex-1">
              <SearchIcon className="absolute left-4 top-1/2 -translate-y-1/2 text-zinc-400" size={16} />
              <Input defaultValue="Front-End Developer" className="h-12 rounded-xl pl-11 font-semibold" />
            </div>
            <div className="relative w-56">
              <MapPinIcon className="absolute left-4 top-1/2 -translate-y-1/2 text-zinc-400" size={16} />
              <Input placeholder="City or country" className="h-12 rounded-xl pl-11" />
            </div>
            <Button size="lg" className="h-12 rounded-xl bg-violet-600 px-7 font-bold hover:bg-violet-700">
              Search
            </Button>
          </div>

          <div className="mb-5 flex gap-2.5 text-sm font-semibold text-zinc-700">
            {["Work mode", "Skills", "Seniority"].map((f) => (
              <div key={f} className="rounded-full border border-zinc-200 bg-white px-3.5 py-2">{f} ▾</div>
            ))}
            <div className="ml-auto text-zinc-500">Most Relevant ▾</div>
          </div>

          <div className="flex flex-col gap-2.5">
            {JOBS.map((job) => (
              <div
                key={job.company}
                className={`flex items-center justify-between rounded-2xl border bg-white px-4.5 py-4 ${job.selected ? "border-violet-600" : "border-zinc-200"}`}
              >
                <div className="flex items-center gap-3.5">
                  <div className={`flex h-10 w-10 items-center justify-center rounded-xl text-[13px] font-extrabold ${job.color}`}>{job.initials}</div>
                  <div>
                    <div className="text-[15px] font-bold text-zinc-900">{job.role}</div>
                    <div className="text-[13px] font-medium text-zinc-500">{job.company} &middot; IT & Telecommunications</div>
                  </div>
                </div>
                <div className="flex items-center gap-4">
                  <span className="text-xs font-medium text-zinc-400">{job.posted}</span>
                  <Button
                    size="sm"
                    className={job.selected ? "bg-violet-600 font-bold hover:bg-violet-700" : "border-violet-600 bg-white font-bold text-violet-600 hover:bg-violet-50"}
                    variant={job.selected ? "default" : "outline"}
                  >
                    Auto Apply
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Detail panel — shown when a job is selected */}
        <aside className="h-fit w-[380px] flex-none rounded-2xl border border-zinc-200 bg-white p-6">
          <div className="mb-4 flex items-start justify-between">
            <div className="flex gap-3">
              <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-zinc-100 text-sm font-extrabold text-zinc-900">FG</div>
              <div>
                <div className="text-base font-extrabold text-zinc-900">Front-End Developer</div>
                <div className="text-[13px] font-medium text-zinc-500">Focus Group &middot; IT & Telecom</div>
              </div>
            </div>
            <XIcon size={16} className="text-zinc-400" />
          </div>
          <div className="mb-4 flex gap-3.5 text-[13px] font-semibold text-zinc-600">
            <span>Mid-level</span><span>&middot;</span><span>Shoreham-by-Sea, UK</span><span>&middot;</span><span>20h ago</span>
          </div>
          <div className="mb-4 flex flex-wrap gap-1.5">
            {["CSS3", "Figma", "JavaScript", "Responsive Design"].map((tag) => (
              <span key={tag} className="rounded-full bg-violet-100 px-2.5 py-1 text-[11px] font-bold text-violet-700">{tag}</span>
            ))}
          </div>
          <p className="mb-5 text-[13.5px] leading-relaxed text-zinc-700">
            Seeking a Front-End Developer to build responsive, accessible templates, translate Figma
            designs into Tailwind components, and optimize UI performance.
          </p>
          <div className="flex gap-2.5">
            <Button variant="outline" className="flex-1 font-bold">Save</Button>
            <Button className="flex-1 bg-violet-600 font-bold hover:bg-violet-700">Auto Apply</Button>
          </div>
        </aside>
      </main>
    </div>
  );
}
