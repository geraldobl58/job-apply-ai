import { Button } from "@/components/ui/button";
import { CheckIcon, UserIcon, ZapIcon, ShieldIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

const TABS = ["Quick Settings", "Job Preferences", "Answer Library", "Rejection Reasons"];

const MODES = [
  { key: "auto", icon: ZapIcon, title: "Auto mode", desc: "Fully hands-off. Our agent finds and applies for you." },
  { key: "hybrid", icon: UserIcon, title: "Hybrid mode", desc: "Best balance. We auto-apply to 75%+ matches, you decide the rest.", selected: true },
  { key: "review", icon: ShieldIcon, title: "Review mode", desc: "Full control. You approve every match before it's sent." },
];

export function PreferencesPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/preferences" />
      <main className="flex-1 bg-zinc-50 px-11 py-9">
        <div className="mb-5 flex items-start justify-between">
          <h1 className="text-2xl font-extrabold text-zinc-900">Preferences</h1>
          <Button className="bg-violet-600 font-bold hover:bg-violet-700">Save Settings</Button>
        </div>

        <div className="mb-6 flex gap-6 border-b border-zinc-200 text-sm font-semibold">
          {TABS.map((tab, i) => (
            <div key={tab} className={i === 0 ? "border-b-2 border-violet-600 pb-3 font-bold text-violet-600" : "pb-3 text-zinc-500"}>
              {tab}
              {tab === "Answer Library" && <span className="ml-1.5 rounded-full bg-violet-100 px-1.5 py-0.5 text-[11px] font-bold text-violet-700">5</span>}
            </div>
          ))}
        </div>

        <div className="mb-7 flex items-center justify-between rounded-2xl border border-violet-200 bg-violet-50 px-5 py-4">
          <div>
            <div className="text-sm font-bold text-violet-950">5 common application questions are still unanswered</div>
            <div className="text-[13px] font-medium text-violet-700">Answer them once to speed up every future application.</div>
          </div>
          <Button size="sm" className="bg-violet-600 font-bold hover:bg-violet-700">Open Answer Library</Button>
        </div>

        <div className="mb-2.5 text-[15px] font-bold text-zinc-900">Application mode</div>
        <div className="mb-8 grid grid-cols-3 gap-3.5">
          {MODES.map((m) => (
            <div
              key={m.key}
              className={`relative rounded-2xl border-[1.5px] p-4.5 ${m.selected ? "border-violet-600 bg-violet-50" : "border-zinc-200"}`}
            >
              {m.selected && (
                <div className="absolute right-3.5 top-3.5 flex h-5 w-5 items-center justify-center rounded-full bg-violet-600">
                  <CheckIcon size={11} className="text-white" />
                </div>
              )}
              <m.icon size={20} className="text-violet-600" />
              <div className={`mb-1 mt-2.5 text-sm font-bold ${m.selected ? "text-violet-950" : "text-zinc-900"}`}>{m.title}</div>
              <div className={`text-[12.5px] leading-relaxed ${m.selected ? "text-violet-700" : "text-zinc-500"}`}>{m.desc}</div>
            </div>
          ))}
        </div>

        <div className="mb-2.5 text-[15px] font-bold text-zinc-900">Job titles</div>
        <div className="mb-7 flex flex-wrap gap-2 rounded-xl border border-zinc-200 p-3.5">
          {["Front-End Developer", "React Developer"].map((t) => (
            <span key={t} className="rounded-full bg-zinc-100 px-2.5 py-1.5 text-[12.5px] font-semibold text-zinc-700">{t}</span>
          ))}
          <span className="px-1 py-1.5 text-[12.5px] font-medium text-zinc-400">Add job title +</span>
        </div>

        <div className="mb-2.5 text-[15px] font-bold text-zinc-900">Your resumes</div>
        <div className="flex items-center justify-between rounded-xl border border-zinc-200 px-4.5 py-4">
          <span className="text-[13px] font-medium text-zinc-500">No resume uploaded yet</span>
          <Button size="sm" className="bg-violet-600 font-bold hover:bg-violet-700">Upload Resume</Button>
        </div>
      </main>
    </div>
  );
}
