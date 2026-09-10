import { Button } from "@/components/ui/button";
import { LockIcon, PlayIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

export function InterviewBuddyPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/interview-buddy" />
      <main className="flex flex-1 flex-col items-center bg-zinc-50 px-11 py-9">
        <div className="mb-6 w-full">
          <h1 className="text-2xl font-extrabold text-zinc-900">Interview Buddy (Desktop)</h1>
          <p className="mt-1.5 text-sm font-medium text-zinc-500">Real-time interview assistance, invisible to screen sharing.</p>
        </div>

        <div className="mb-6.5 flex h-[420px] w-[900px] items-center justify-center rounded-2xl bg-[radial-gradient(circle_at_50%_45%,#7c3aed,#1c0f3d_70%)]">
          <div className="flex h-16 w-16 items-center justify-center rounded-full bg-white/20 backdrop-blur">
            <PlayIcon size={24} className="fill-white text-white" />
          </div>
        </div>

        <Button size="lg" className="mb-3 gap-2.5 bg-emerald-600 font-bold hover:bg-emerald-700">
          <LockIcon size={15} /> Unlock to access
        </Button>
        <div className="mb-5 text-[13px] font-semibold text-zinc-400">Available on Windows and macOS</div>

        <div className="w-[900px] rounded-xl border border-violet-200 bg-violet-50 p-4.5 text-[13px] leading-relaxed text-violet-800">
          The desktop app only listens to the interviewer&apos;s audio, not your microphone — it won&apos;t
          react during a solo test, and that&apos;s expected.
        </div>
      </main>
    </div>
  );
}
