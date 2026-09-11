"use client";

import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";

import { MOCK_INTERVIEW_STATUS_LABEL, type MockInterviewSession } from "../../types";

type SessionListProps = {
  sessions: MockInterviewSession[];
  isLoading: boolean;
  onOpen: (session: MockInterviewSession) => void;
};

export function SessionList({ sessions, isLoading, onOpen }: SessionListProps) {
  if (isLoading) {
    return (
      <div className="flex flex-col gap-2">
        {Array.from({ length: 2 }).map((_, index) => (
          <Skeleton key={index} className="h-16 w-full rounded-xl" />
        ))}
      </div>
    );
  }

  if (sessions.length === 0) {
    return (
      <p className="text-sm text-muted-foreground">
        Nenhuma prática pra essa vaga ainda.
      </p>
    );
  }

  return (
    <div className="flex flex-col gap-2">
      {sessions.map((session) => (
        <button
          key={session.id}
          type="button"
          onClick={() => onOpen(session)}
          className="flex items-center justify-between rounded-xl border bg-card px-4 py-3 text-left transition-colors hover:bg-accent/40"
        >
          <span className="text-sm font-medium">
            {new Date(session.createdAt).toLocaleString("pt-BR")}
          </span>
          <Badge variant={session.status === "COMPLETED" ? "secondary" : "outline"}>
            {MOCK_INTERVIEW_STATUS_LABEL[session.status]}
          </Badge>
        </button>
      ))}
    </div>
  );
}
