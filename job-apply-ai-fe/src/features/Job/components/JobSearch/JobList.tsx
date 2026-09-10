"use client";

import { BookmarkIcon } from "lucide-react";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";

import type { Job, PagedResponse } from "../../types";

type JobListProps = {
  jobs: Job[];
  page?: PagedResponse<Job>;
  isLoading: boolean;
  selectedJobId?: string;
  onSelect: (job: Job) => void;
  onToggleSaved: (id: string) => void;
  isTogglingSaved: boolean;
  onPageChange: (page: number) => void;
};

export function JobList({
  jobs,
  page,
  isLoading,
  selectedJobId,
  onSelect,
  onToggleSaved,
  isTogglingSaved,
  onPageChange,
}: JobListProps) {
  if (isLoading) {
    return (
      <div className="flex flex-col gap-2.5">
        {Array.from({ length: 5 }).map((_, index) => (
          <Skeleton key={index} className="h-[68px] w-full rounded-2xl" />
        ))}
      </div>
    );
  }

  if (jobs.length === 0) {
    return (
      <div className="rounded-2xl border border-dashed p-8 text-center text-sm text-muted-foreground">
        Nenhuma vaga encontrada com esses filtros.
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-col gap-2.5">
        {jobs.map((job) => {
          const selected = job.id === selectedJobId;
          return (
            <div
              key={job.id}
              role="button"
              tabIndex={0}
              onClick={() => onSelect(job)}
              onKeyDown={(event) => {
                if (event.key === "Enter" || event.key === " ") {
                  event.preventDefault();
                  onSelect(job);
                }
              }}
              className={`flex cursor-pointer items-center justify-between rounded-2xl border bg-card px-4 py-3.5 text-left transition-colors ${
                selected ? "border-primary" : "border-border hover:bg-accent/40"
              }`}
            >
              <div className="flex min-w-0 items-center gap-3">
                <div className="flex size-10 flex-none items-center justify-center rounded-xl bg-muted text-xs font-bold text-muted-foreground">
                  {job.company.slice(0, 2).toUpperCase()}
                </div>
                <div className="min-w-0">
                  <div className="truncate text-sm font-semibold">{job.title}</div>
                  <div className="truncate text-xs text-muted-foreground">
                    {job.company}
                    {job.location ? ` · ${job.location}` : ""}
                  </div>
                </div>
              </div>
              <div className="flex flex-none items-center gap-3">
                {job.matchScore !== null && (
                  <Badge variant="secondary">{Math.round(job.matchScore)}%</Badge>
                )}
                <Button
                  type="button"
                  variant="ghost"
                  size="icon"
                  disabled={isTogglingSaved}
                  onClick={(event) => {
                    event.stopPropagation();
                    onToggleSaved(job.id);
                  }}
                >
                  <BookmarkIcon
                    className={`size-4 ${job.saved ? "fill-primary text-primary" : ""}`}
                  />
                </Button>
              </div>
            </div>
          );
        })}
      </div>

      {page && page.totalPages > 1 && (
        <div className="flex items-center justify-between text-sm text-muted-foreground">
          <span>
            Página {page.number + 1} de {page.totalPages} · {page.totalElements} vagas
          </span>
          <div className="flex gap-2">
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={page.first}
              onClick={() => onPageChange(page.number - 1)}
            >
              Anterior
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={page.last}
              onClick={() => onPageChange(page.number + 1)}
            >
              Próxima
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}
