import { Button } from "@/components/ui/button";
import { FileTextIcon } from "lucide-react";
import { AppSidebar } from "./AppSidebar";

export function ResumesPage() {
  return (
    <div className="flex min-h-screen bg-white">
      <AppSidebar activeHref="/resumes" />
      <main className="flex flex-1 items-center justify-center bg-zinc-50">
        <div className="text-center">
          <div className="mx-auto mb-5.5 flex h-19 w-19 items-center justify-center rounded-3xl bg-violet-50">
            <FileTextIcon size={32} className="text-violet-600" strokeWidth={1.6} />
          </div>
          <div className="mb-1.5 text-xl font-extrabold text-zinc-900">No resumes found</div>
          <div className="mb-5 text-sm font-medium text-zinc-500">Let&apos;s create your first resume.</div>
          <Button size="lg" className="bg-violet-600 font-bold hover:bg-violet-700">Create Resume</Button>
        </div>
      </main>
    </div>
  );
}
