"use client";

import { Badge } from "@/components/ui/badge";

type KanbanColumnProps = {
  title: string;
  count: number;
  emptyHint: string;
  headerAction?: React.ReactNode;
  children: React.ReactNode;
};

export function KanbanColumn({
  title,
  count,
  emptyHint,
  headerAction,
  children,
}: KanbanColumnProps) {
  return (
    <div className="flex w-64 min-w-64 flex-none snap-start flex-col gap-2.5">
      <div className="flex items-center gap-2 px-1">
        <span className="text-sm font-bold">{title}</span>
        <Badge variant="secondary">{count}</Badge>
        {headerAction}
      </div>
      <div className="flex flex-col gap-2.5">
        {count === 0 ? (
          <div className="rounded-xl border border-dashed p-6 text-center text-xs font-medium text-muted-foreground">
            {emptyHint}
          </div>
        ) : (
          children
        )}
      </div>
    </div>
  );
}
