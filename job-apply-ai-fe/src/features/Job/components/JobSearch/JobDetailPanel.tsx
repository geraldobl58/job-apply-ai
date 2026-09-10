"use client";

import { BookmarkIcon, ExternalLinkIcon } from "lucide-react";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";

import type { Job } from "../../types";

type JobDetailPanelProps = {
  job?: Job;
  onToggleSaved: (id: string) => void;
  isTogglingSaved: boolean;
};

export function JobDetailPanel({
  job,
  onToggleSaved,
  isTogglingSaved,
}: JobDetailPanelProps) {
  if (!job) {
    return (
      <Card className="h-fit w-[380px] flex-none">
        <CardContent className="py-10 text-center text-sm text-muted-foreground">
          Selecione uma vaga na lista pra ver os detalhes.
        </CardContent>
      </Card>
    );
  }

  return (
    <Card className="h-fit w-[380px] flex-none">
      <CardHeader>
        <CardTitle className="text-base">{job.title}</CardTitle>
        <p className="text-sm text-muted-foreground">
          {job.company}
          {job.location ? ` · ${job.location}` : ""}
        </p>
      </CardHeader>
      <CardContent className="flex flex-col gap-4">
        <div className="flex flex-wrap gap-1.5">
          <Badge variant="outline">{job.source}</Badge>
          {job.workMode && <Badge variant="outline">{job.workMode}</Badge>}
          {job.matchScore !== null && (
            <Badge variant="secondary">{Math.round(job.matchScore)}% match</Badge>
          )}
          {job.remoteEligibleLatam && (
            <Badge variant="outline">Remoto p/ LATAM</Badge>
          )}
        </div>

        <p className="max-h-[420px] overflow-y-auto text-sm leading-relaxed whitespace-pre-line text-foreground">
          {job.description}
        </p>

        <div className="flex gap-2.5">
          <Button
            type="button"
            variant={job.saved ? "default" : "outline"}
            className="flex-1"
            disabled={isTogglingSaved}
            onClick={() => onToggleSaved(job.id)}
          >
            <BookmarkIcon className="size-4" />
            {job.saved ? "Salva" : "Salvar"}
          </Button>
          <Button type="button" variant="outline" asChild>
            <a href={job.url} target="_blank" rel="noreferrer">
              <ExternalLinkIcon className="size-4" />
            </a>
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}
