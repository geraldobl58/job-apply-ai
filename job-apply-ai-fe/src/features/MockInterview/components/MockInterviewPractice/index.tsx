"use client";

import { useState } from "react";
import { HeadphonesIcon, PlusIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useJob } from "@/features/Job/hooks/use-job";

import { useMockInterviewSessions } from "../../hooks/use-mock-interview-sessions";
import type { MockInterviewSession } from "../../types";
import { JobPickerDialog } from "./JobPickerDialog";
import { SessionDetailDrawer } from "./SessionDetailDrawer";
import { SessionList } from "./SessionList";

export function MockInterviewPractice() {
  const [pickerOpen, setPickerOpen] = useState(false);
  const [activeJobId, setActiveJobId] = useState<string>();
  const [selectedSessionId, setSelectedSessionId] = useState<string>();

  const { job } = useJob(activeJobId ?? "");
  const { sessions, isLoading } = useMockInterviewSessions(activeJobId);
  const selectedSession = sessions.find((session) => session.id === selectedSessionId);

  const handleStarted = (session: MockInterviewSession) => {
    setActiveJobId(session.jobId);
    setSelectedSessionId(session.id);
  };

  return (
    <div className="flex flex-col gap-4 p-6">
      <div className="flex items-start justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold tracking-tight">Mock Interviews</h1>
          <p className="text-sm text-muted-foreground">
            Prática de entrevista com IA a partir de uma vaga real — sem nota
            numérica, só feedback por resposta.
          </p>
        </div>
        <Button onClick={() => setPickerOpen(true)}>
          <PlusIcon className="size-4" />
          Nova prática
        </Button>
      </div>

      {!activeJobId ? (
        <Card className="max-w-lg">
          <CardContent className="flex flex-col items-center gap-3 py-12 text-center">
            <div className="flex size-14 items-center justify-center rounded-2xl bg-muted">
              <HeadphonesIcon
                className="size-6 text-muted-foreground"
                strokeWidth={1.5}
              />
            </div>
            <div className="font-semibold">Nenhuma vaga selecionada</div>
            <p className="text-sm text-muted-foreground">
              Clique em &quot;Nova prática&quot; e escolha uma vaga coletada
              pra gerar 5 perguntas de entrevista.
            </p>
          </CardContent>
        </Card>
      ) : (
        <Card className="max-w-lg">
          <CardHeader>
            <CardTitle className="text-base">{job?.title}</CardTitle>
            <p className="text-sm text-muted-foreground">{job?.company}</p>
          </CardHeader>
          <CardContent>
            <SessionList
              sessions={sessions}
              isLoading={isLoading}
              onOpen={(session) => setSelectedSessionId(session.id)}
            />
          </CardContent>
        </Card>
      )}

      <JobPickerDialog
        open={pickerOpen}
        onOpenChange={setPickerOpen}
        onStarted={handleStarted}
      />

      <SessionDetailDrawer
        session={selectedSession}
        open={!!selectedSessionId}
        onOpenChange={(open) => !open && setSelectedSessionId(undefined)}
      />
    </div>
  );
}
