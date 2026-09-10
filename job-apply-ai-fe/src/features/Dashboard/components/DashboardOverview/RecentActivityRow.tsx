import Link from "next/link";

import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import { useJob } from "@/features/Job/hooks/use-job";

import { JOB_APPLICATION_STATUS_LABEL } from "@/features/Application/types";
import type { JobApplication } from "@/features/Application/types";

export function RecentActivityRow({ application }: { application: JobApplication }) {
  const { job, isLoading } = useJob(application.jobId);

  return (
    <Link
      href="/dashboard/applications"
      className="grid grid-cols-[2fr_1fr] items-center gap-3 border-t px-1 py-3 text-sm first:border-t-0 hover:bg-accent/40"
    >
      {isLoading ? (
        <div className="flex flex-col gap-1.5">
          <Skeleton className="h-4 w-3/4" />
          <Skeleton className="h-3 w-1/2" />
        </div>
      ) : (
        <div className="min-w-0">
          <div className="truncate font-semibold">{job?.title ?? "Vaga removida"}</div>
          <div className="truncate text-xs text-muted-foreground">{job?.company}</div>
        </div>
      )}
      <div className="justify-self-end">
        <Badge variant="secondary">
          {JOB_APPLICATION_STATUS_LABEL[application.status]}
        </Badge>
      </div>
    </Link>
  );
}
