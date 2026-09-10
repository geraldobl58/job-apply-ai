"use client";

import { DownloadIcon, FileTextIcon } from "lucide-react";

import { API_URL } from "@/config/api";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { useJob } from "@/features/Job/hooks/use-job";

import { JOB_APPLICATION_STATUS_LABEL, type JobApplication } from "../../types";

type DocumentCardProps = {
  application: JobApplication;
  docType: "resume" | "coverLetter";
  onOpen: () => void;
};

export function DocumentCard({ application, docType, onOpen }: DocumentCardProps) {
  const { job, isLoading } = useJob(application.jobId);
  const downloadPath =
    docType === "resume"
      ? `${API_URL}/api/v1/application/${application.jobId}/resume.docx`
      : `${API_URL}/api/v1/application/${application.jobId}/cover-letter.docx`;

  return (
    <Card>
      <CardContent className="flex flex-col gap-3.5">
        <div className="flex h-24 items-center justify-center rounded-xl bg-muted">
          <FileTextIcon className="size-8 text-muted-foreground" strokeWidth={1.5} />
        </div>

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

        <div className="flex gap-2">
          <Button type="button" variant="outline" className="flex-1" onClick={onOpen}>
            Ver
          </Button>
          <Button type="button" variant="outline" asChild>
            <a href={downloadPath}>
              <DownloadIcon className="size-4" />
            </a>
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}
