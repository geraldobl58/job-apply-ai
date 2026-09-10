import { Button } from "@/components/ui/button";
import { XIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

/** `isCreateOpen` stands in for real dialog state (e.g. shadcn <Dialog>). */
export function MockInterviewsPage({ isCreateOpen = true }: { isCreateOpen?: boolean }) {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/mock-interviews" />
      <main className={`relative flex-1 bg-zinc-50 px-11 py-9 ${isCreateOpen ? "blur-[1.5px]" : ""}`}>
        <div className="mb-6 flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-zinc-900">Mock Job Interviews</h1>
            <p className="mt-1.5 text-sm font-medium text-zinc-500">Practice for your next application with an AI interviewer.</p>
          </div>
          <Button className="bg-violet-600 font-bold hover:bg-violet-700">+ New Job Interview</Button>
        </div>
        <div className="flex w-[340px] items-center justify-between rounded-2xl border border-zinc-200 bg-white p-4.5">
          <div>
            <div className="text-[15px] font-bold text-zinc-900">Specialized Developer</div>
            <div className="mt-0.5 text-xs font-medium text-zinc-400">Created 8 seconds ago</div>
          </div>
          <Button size="sm" className="bg-violet-600 font-bold hover:bg-violet-700">View</Button>
        </div>
      </main>

      {isCreateOpen && (
        <div className="absolute inset-0 flex items-center justify-center bg-zinc-950/45">
          <div className="w-[520px] rounded-2xl bg-white p-8 shadow-2xl">
            <div className="mb-5.5 flex items-center justify-between">
              <span className="text-lg font-extrabold text-zinc-900">Create New Mock Interview</span>
              <XIcon size={16} className="text-zinc-400" />
            </div>
            <div className="mb-2 text-sm font-bold text-zinc-900">Choose base resume</div>
            <div className="mb-4.5 rounded-xl border border-zinc-200 p-3.5">
              <div className="text-[13.5px] font-bold text-zinc-900">Geraldo_Barbosa_Luiz_CV_English.pdf</div>
              <div className="mt-0.5 text-xs font-medium text-zinc-400">Created 1 year ago</div>
            </div>
            <div className="mb-2 text-sm font-bold text-zinc-900">Select a saved job</div>
            <div className="mb-2.5 rounded-xl border border-zinc-200 p-3.5">
              <div className="text-[13.5px] font-bold text-zinc-900">Specialized Developer</div>
              <div className="mt-0.5 text-xs font-medium text-zinc-400">Not specified</div>
            </div>
            <div className="mb-5.5 text-sm font-semibold text-violet-600">or paste job description</div>
            <Button size="lg" className="w-full bg-violet-600 font-bold hover:bg-violet-700">Generate</Button>
          </div>
        </div>
      )}
    </div>
  );
}
