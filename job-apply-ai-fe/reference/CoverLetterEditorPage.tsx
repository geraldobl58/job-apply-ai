import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { ArrowLeftIcon, UndoIcon, RedoIcon, ArrowUpIcon } from "lucide-react";

const SUGGESTIONS = ["Make more formal", "Translate to Spanish", "Make more catchy", "Make it shorter", "Tailor to a technical role"];

export function CoverLetterEditorPage() {
  return (
    <div className="flex min-h-screen flex-col bg-white">
      <div className="flex items-center justify-between border-b border-zinc-200 px-8 py-4">
        <div className="flex items-center gap-3.5">
          <Button variant="outline" size="sm" className="gap-1.5 font-semibold"><ArrowLeftIcon size={14} /> Save & Exit</Button>
          <span className="text-[15px] font-bold text-zinc-400">Netflix &middot; Head of People</span>
        </div>
        <div className="flex items-center gap-2.5">
          <Button variant="outline" size="icon"><UndoIcon size={14} /></Button>
          <Button variant="outline" size="icon"><RedoIcon size={14} /></Button>
          <Button variant="outline" className="font-bold">Copy</Button>
          <Button className="bg-violet-600 font-bold hover:bg-violet-700">Download PDF</Button>
        </div>
      </div>

      <div className="flex flex-1">
        <div className="flex flex-1 justify-center bg-zinc-100 py-11">
          <div className="h-fit w-[640px] rounded bg-white p-14 shadow-sm">
            <div className="text-xl font-extrabold text-zinc-900">Geraldo Barbosa Luiz</div>
            <div className="mb-5 mt-1.5 text-[13px] font-medium text-zinc-500">geraldobl58@gmail.com</div>
            <div className="mb-5 border-t border-zinc-200" />
            <p className="mb-4 text-[13.5px] leading-loose text-zinc-700">Dear Hiring Manager,</p>
            <p className="mb-4 text-[13.5px] leading-loose text-zinc-700">
              I am a front-end developer with over 13 years of experience building systems for medium
              and large companies. My expertise includes ReactJS, Angular, TypeScript, and Node.js, with
              a focus on scalable, high-performance e-commerce platforms.
            </p>
            <p className="text-[13.5px] leading-loose text-zinc-700">
              At Via Varejo, I developed platforms for brands like HP and Nike, integrating them into
              e-commerce infrastructure and building dashboards used company-wide.
            </p>
          </div>
        </div>

        <aside className="w-[360px] flex-none border-l border-zinc-200 p-6">
          <div className="mb-4.5 flex items-center gap-2">
            <span className="text-base font-extrabold text-zinc-900">AI Edit</span>
            <span className="rounded-md bg-zinc-900 px-1.5 py-0.5 text-[10px] font-bold text-white">BETA</span>
          </div>
          <div className="mb-5 rounded-xl bg-zinc-50 p-3.5 text-[13px] leading-relaxed text-zinc-600">
            Tell me how you&apos;d like your text transformed — try &quot;Fix grammar&quot; or &quot;Make it more concise&quot;.
          </div>
          <div className="mb-4 flex flex-wrap gap-2">
            {SUGGESTIONS.map((s) => (
              <span key={s} className="cursor-pointer rounded-full bg-zinc-100 px-3 py-2 text-xs font-semibold text-zinc-700 hover:bg-zinc-200">
                {s}
              </span>
            ))}
          </div>
          <div className="flex items-center gap-2 rounded-xl border border-zinc-200 p-1.5 pl-3.5">
            <Textarea placeholder="Suggest changes..." className="min-h-9 flex-1 resize-none border-0 p-1.5 shadow-none focus-visible:ring-0" rows={1} />
            <Button size="icon" className="h-8 w-8 rounded-lg bg-violet-600 hover:bg-violet-700">
              <ArrowUpIcon size={14} />
            </Button>
          </div>
        </aside>
      </div>
    </div>
  );
}
