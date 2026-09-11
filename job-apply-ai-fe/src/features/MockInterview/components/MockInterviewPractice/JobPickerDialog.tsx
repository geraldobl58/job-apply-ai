"use client";

import { useState } from "react";
import { SearchIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { useJobs } from "@/features/Job/hooks/use-jobs";

import { useStartMockInterview } from "../../hooks/use-start-mock-interview";
import type { MockInterviewSession } from "../../types";

type JobPickerDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onStarted: (session: MockInterviewSession) => void;
};

export function JobPickerDialog({
  open,
  onOpenChange,
  onStarted,
}: JobPickerDialogProps) {
  const [company, setCompany] = useState("");
  const { jobs, isLoading } = useJobs({
    page: 0,
    size: 20,
    sortBy: "CREATED_AT",
    direction: "DESC",
    company: company || undefined,
  });
  const start = useStartMockInterview();

  const handlePick = async (jobId: string) => {
    try {
      const session = await start.mutateAsync(jobId);
      onOpenChange(false);
      onStarted(session);
    } catch {
      // erro já exibido via toast no onError do hook
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>Nova prática de entrevista</DialogTitle>
          <DialogDescription>
            Escolha uma vaga coletada. A IA gera 5 perguntas de entrevista
            contextualizadas por ela.
          </DialogDescription>
        </DialogHeader>

        <div className="relative">
          <SearchIcon className="absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Filtrar por empresa"
            className="pl-9"
            value={company}
            onChange={(event) => setCompany(event.target.value)}
          />
        </div>

        <div className="flex max-h-[28rem] flex-col gap-1.5 overflow-y-auto">
          {isLoading && (
            <p className="p-4 text-center text-sm text-muted-foreground">
              Carregando…
            </p>
          )}
          {!isLoading && jobs.length === 0 && (
            <p className="p-4 text-center text-sm text-muted-foreground">
              Nenhuma vaga encontrada.
            </p>
          )}
          {jobs.map((job) => (
            <Button
              key={job.id}
              type="button"
              variant="ghost"
              className="h-auto w-full min-w-0 justify-start overflow-hidden px-3 py-2.5"
              disabled={start.isPending}
              onClick={() => handlePick(job.id)}
            >
              <div className="flex min-w-0 flex-1 flex-col items-start">
                <span className="truncate text-sm font-semibold">{job.title}</span>
                <span className="truncate text-xs text-muted-foreground">
                  {job.company}
                </span>
              </div>
            </Button>
          ))}
        </div>
      </DialogContent>
    </Dialog>
  );
}
