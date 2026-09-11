"use client";

import { useState } from "react";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";

import { useJobs } from "../../hooks/use-jobs";
import { useJobsFiltersState } from "../../hooks/use-jobs-filters-state";
import { useToggleJobSaved } from "../../hooks/use-toggle-job-saved";
import { JobDetailDrawer } from "./JobDetailDrawer";
import { JobFilters } from "./JobFilters";
import { JobList } from "./JobList";

type JobSearchProps = {
  title?: string;
  description?: string;
  /** Vagas Salvas usa isso pra travar o filtro em saved=true e esconder o toggle. */
  forcedSaved?: boolean;
};

export function JobSearch({
  title = "Buscar vagas",
  description = "Vagas coletadas dos ATS integrados, pontuadas contra o seu perfil.",
  forcedSaved = false,
}: JobSearchProps) {
  const filters = useJobsFiltersState();
  const { jobs, page, isLoading, error, refetch } = useJobs({
    page: filters.page,
    size: 20,
    // Match % primeiro, não data de coleta — senão o board coletado por
    // último domina o topo da lista, relevante ou não.
    sortBy: "MATCH_SCORE",
    direction: "DESC",
    company: filters.company || undefined,
    location: filters.location || undefined,
    workMode: filters.workMode,
    source: filters.source,
    saved: forcedSaved ? true : filters.savedOnly || undefined,
    remoteOnly: filters.remoteOnly || undefined,
    minScore: filters.minScore,
  });
  const toggleSaved = useToggleJobSaved();

  const [selectedJobId, setSelectedJobId] = useState<string>();
  const selectedJob = jobs.find((job) => job.id === selectedJobId);

  if (error) {
    return (
      <Card className="m-6">
        <CardHeader>
          <CardTitle>Não foi possível carregar as vagas</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col gap-4">
          <p className="text-sm text-muted-foreground">{error.message}</p>
          <Button className="w-fit" onClick={() => refetch()}>
            Tentar novamente
          </Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <div className="flex flex-col gap-4 p-6">
      <div>
        <h1 className="text-2xl font-extrabold tracking-tight">{title}</h1>
        <p className="text-sm text-muted-foreground">{description}</p>
      </div>

      <JobFilters
        control={filters.control}
        workMode={filters.workMode}
        source={filters.source}
        savedOnly={filters.savedOnly}
        remoteOnly={filters.remoteOnly}
        minScore={filters.minScore}
        hideSavedToggle={forcedSaved}
        onWorkModeChange={filters.setWorkMode}
        onSourceChange={filters.setSource}
        onSavedOnlyChange={filters.setSavedOnly}
        onRemoteOnlyChange={filters.setRemoteOnly}
        onMinScoreChange={filters.setMinScore}
        onClear={filters.clearFilters}
      />

      <JobList
        jobs={jobs}
        page={page}
        isLoading={isLoading}
        selectedJobId={selectedJob?.id}
        onSelect={(job) => setSelectedJobId(job.id)}
        onToggleSaved={(id) => toggleSaved.mutate(id)}
        isTogglingSaved={toggleSaved.isPending}
        onPageChange={filters.setPage}
      />

      <JobDetailDrawer
        job={selectedJob}
        open={!!selectedJobId}
        onOpenChange={(open) => !open && setSelectedJobId(undefined)}
        onToggleSaved={(id) => toggleSaved.mutate(id)}
        isTogglingSaved={toggleSaved.isPending}
      />
    </div>
  );
}
