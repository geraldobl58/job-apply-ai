"use client";

import { AlertTriangleIcon, ArrowRightIcon, Trash2Icon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Skeleton } from "@/components/ui/skeleton";
import { useJob } from "@/features/Job/hooks/use-job";

import type { JobApplication } from "../../types";

function formatDate(value: string) {
  return new Date(value).toLocaleDateString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

type ApplicationCardProps = {
  application: JobApplication;
  onOpen: () => void;
  primaryAction?: { label: string; onClick: () => void; loading?: boolean };
  /** Omitido pra candidaturas já descartadas — não há o que descartar de novo. */
  onDiscard?: () => void;
  discardLoading?: boolean;
  selectable?: boolean;
  selected?: boolean;
  onSelectChange?: (selected: boolean) => void;
};

export function ApplicationCard({
  application,
  onOpen,
  primaryAction,
  onDiscard,
  discardLoading,
  selectable,
  selected,
  onSelectChange,
}: ApplicationCardProps) {
  const { job, isLoading } = useJob(application.jobId);

  return (
    <div className="rounded-xl border bg-card p-3.5 text-sm">
      <div className="mb-2 flex items-start justify-between gap-2">
        <button type="button" onClick={onOpen} className="min-w-0 flex-1 text-left">
          {isLoading ? (
            <div className="flex flex-col gap-1.5">
              <Skeleton className="h-4 w-3/4" />
              <Skeleton className="h-3 w-1/2" />
            </div>
          ) : (
            <>
              <div className="truncate font-semibold">{job?.title ?? "Vaga removida"}</div>
              <div className="truncate text-xs text-muted-foreground">{job?.company}</div>
            </>
          )}
        </button>
        {selectable && (
          <Checkbox
            checked={selected}
            onCheckedChange={(checked) => onSelectChange?.(checked === true)}
          />
        )}
      </div>

      {application.atsWarnings.length > 0 && (
        <div className="mb-2 flex items-center gap-1 text-xs text-amber-600">
          <AlertTriangleIcon className="size-3.5" />
          {application.atsWarnings.length} aviso(s) de ATS
        </div>
      )}

      {application.respondedAt ? (
        <div className="mb-2 text-xs text-muted-foreground">
          Respondida em {formatDate(application.respondedAt)}
        </div>
      ) : application.sentAt ? (
        <div className="mb-2 text-xs text-muted-foreground">
          Enviada em {formatDate(application.sentAt)}
        </div>
      ) : null}

      {(primaryAction || onDiscard) && (
        <div className="flex items-center gap-2">
          {primaryAction && (
            <Button
              type="button"
              size="sm"
              className="flex-1"
              disabled={primaryAction.loading}
              onClick={primaryAction.onClick}
            >
              {primaryAction.label}
              <ArrowRightIcon className="size-3.5" />
            </Button>
          )}
          {onDiscard && (
            <Button
              type="button"
              size="icon"
              variant="ghost"
              disabled={discardLoading}
              onClick={onDiscard}
            >
              <Trash2Icon className="size-4" />
            </Button>
          )}
        </div>
      )}
    </div>
  );
}
