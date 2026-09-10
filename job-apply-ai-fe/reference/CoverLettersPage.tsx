import { Button } from "@/components/ui/button";
import { AppSidebar } from "./AppSidebar";

const LETTERS = [
  { title: "Netflix · Head of People", created: "Created 2 days ago" },
  { title: "Airbnb · Global HR", created: "Created 1 week ago" },
];

export function CoverLettersPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/cover-letters" />
      <main className="flex-1 bg-zinc-50 px-11 py-9">
        <div className="mb-6 flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-extrabold text-zinc-900">My Cover Letters</h1>
            <p className="mt-1.5 text-sm font-medium text-zinc-500">Generate new letters or reuse one in an application.</p>
          </div>
          <Button className="bg-violet-600 font-bold hover:bg-violet-700">+ New Cover Letter</Button>
        </div>
        <div className="grid grid-cols-3 gap-4">
          {LETTERS.map((letter) => (
            <div key={letter.title} className="rounded-2xl border border-zinc-200 bg-white p-4.5">
              <div className="mb-3.5 flex h-28 flex-col gap-1.5 rounded-xl bg-violet-50 p-3.5">
                <div className="h-1.5 w-3/5 rounded bg-violet-200" />
                <div className="h-1.5 w-11/12 rounded bg-violet-100" />
                <div className="h-1.5 w-4/5 rounded bg-violet-100" />
              </div>
              <div className="text-[15px] font-bold text-zinc-900">{letter.title}</div>
              <div className="mb-3.5 mt-1 text-xs font-medium text-zinc-400">{letter.created}</div>
              <div className="flex gap-2">
                <Button variant="outline" className="flex-1 font-bold">Download</Button>
                <Button className="flex-1 bg-violet-600 font-bold hover:bg-violet-700">Open</Button>
              </div>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
