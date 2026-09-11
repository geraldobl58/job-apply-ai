"use client";

import { DownloadIcon, FileTextIcon, PenLineIcon } from "lucide-react";

import { API_URL } from "@/config/api";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { useJob } from "@/features/Job/hooks/use-job";

import { JOB_APPLICATION_STATUS_LABEL, type JobApplication } from "../../types";

type DocumentCardProps = {
  application: JobApplication;
  onOpen: () => void;
};

export function DocumentCard({ application, onOpen }: DocumentCardProps) {
  const { job, isLoading } = useJob(application.jobId);

  return (
    <Card>
      <CardContent className="flex flex-col gap-3.5">
        {isLoading ? (
          <div className="flex flex-col gap-1.5">
            <Skeleton className="h-4 w-3/4" />
            <Skeleton className="h-3 w-1/2" />
          </div>
        ) : (
          <div className="min-w-0">
            <button
              type="button"
              onClick={onOpen}
              className="truncate text-left text-sm font-semibold hover:underline"
            >
              {job?.title ?? "Vaga removida"}
            </button>
            <div className="truncate text-xs text-muted-foreground">{job?.company}</div>
          </div>
        )}

        <Badge variant="secondary" className="w-fit">
          {JOB_APPLICATION_STATUS_LABEL[application.status]}
        </Badge>

        <div className="flex flex-col gap-2 rounded-lg border p-2.5">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-1.5 text-xs font-medium">
              <FileTextIcon className="size-3.5 text-muted-foreground" />
              Currículo
            </div>
            {application.resumeContentPt || application.resumeContentEn ? (
              <div className="flex items-center gap-1">
                <Button type="button" variant="ghost" size="sm" onClick={onOpen}>
                  Ver
                </Button>
                {application.resumeContentPt && (
                  <Button type="button" variant="ghost" size="sm" className="gap-1 px-1.5" asChild>
                    <a
                      href={`${API_URL}/api/v1/application/${application.jobId}/resume.docx?lang=PT`}
                    >
                      <DownloadIcon className="size-3.5" />
                      PT
                    </a>
                  </Button>
                )}
                {application.resumeContentEn && (
                  <Button type="button" variant="ghost" size="sm" className="gap-1 px-1.5" asChild>
                    <a
                      href={`${API_URL}/api/v1/application/${application.jobId}/resume.docx?lang=EN`}
                    >
                      <DownloadIcon className="size-3.5" />
                      EN
                    </a>
                  </Button>
                )}
              </div>
            ) : (
              <span className="text-xs text-muted-foreground">Ainda não gerado</span>
            )}
          </div>

          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-1.5 text-xs font-medium">
              <PenLineIcon className="size-3.5 text-muted-foreground" />
              Carta
            </div>
            {application.coverLetterContentPt || application.coverLetterContentEn ? (
              <div className="flex items-center gap-1">
                <Button type="button" variant="ghost" size="sm" onClick={onOpen}>
                  Ver
                </Button>
                {application.coverLetterContentPt && (
                  <Button type="button" variant="ghost" size="sm" className="gap-1 px-1.5" asChild>
                    <a
                      href={`${API_URL}/api/v1/application/${application.jobId}/cover-letter.docx?lang=PT`}
                    >
                      <DownloadIcon className="size-3.5" />
                      PT
                    </a>
                  </Button>
                )}
                {application.coverLetterContentEn && (
                  <Button type="button" variant="ghost" size="sm" className="gap-1 px-1.5" asChild>
                    <a
                      href={`${API_URL}/api/v1/application/${application.jobId}/cover-letter.docx?lang=EN`}
                    >
                      <DownloadIcon className="size-3.5" />
                      EN
                    </a>
                  </Button>
                )}
              </div>
            ) : (
              <span className="text-xs text-muted-foreground">Ainda não gerada</span>
            )}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
