"use client";

import { useMemo, useState } from "react";
import { PlusIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Switch } from "@/components/ui/switch";

import { useApplications } from "../../hooks/use-applications";
import { useApproveApplication } from "../../hooks/use-approve-application";
import { useApproveBatch } from "../../hooks/use-approve-batch";
import { useDiscardApplication } from "../../hooks/use-discard-application";
import { useMarkResponded } from "../../hooks/use-mark-responded";
import { useMarkSent } from "../../hooks/use-mark-sent";
import { useSubmitApplication } from "../../hooks/use-submit-application";
import type { JobApplication } from "../../types";
import { ApplicationCard } from "./ApplicationCard";
import { ApplicationDetailSheet } from "./ApplicationDetailSheet";
import { KanbanColumn } from "./KanbanColumn";
import { NewApplicationDialog } from "./NewApplicationDialog";

export function JobHub() {
  const { applications, isLoading, error, refetch } = useApplications({
    page: 0,
    size: 100,
    sortBy: "CREATED_AT",
    direction: "DESC",
  });
  const submit = useSubmitApplication();
  const approve = useApproveApplication();
  const markSent = useMarkSent();
  const markResponded = useMarkResponded();
  const discard = useDiscardApplication();
  const approveBatch = useApproveBatch();

  const [newApplicationOpen, setNewApplicationOpen] = useState(false);
  const [showDiscarded, setShowDiscarded] = useState(false);
  const [selectedApplicationId, setSelectedApplicationId] = useState<string>();
  const [selectedForBatch, setSelectedForBatch] = useState<Set<string>>(new Set());

  const columns = useMemo(() => {
    const byStatus: Record<JobApplication["status"], JobApplication[]> = {
      GENERATED: [],
      AWAITING_APPROVAL: [],
      APPROVED: [],
      SENT: [],
      RESPONDED: [],
      DISCARDED: [],
    };
    for (const application of applications) {
      byStatus[application.status].push(application);
    }
    return byStatus;
  }, [applications]);

  const selectedApplication = applications.find(
    (application) => application.id === selectedApplicationId,
  );

  const toggleBatchSelection = (jobId: string, checked: boolean) => {
    setSelectedForBatch((current) => {
      const next = new Set(current);
      if (checked) next.add(jobId);
      else next.delete(jobId);
      return next;
    });
  };

  const handleApproveBatch = async () => {
    try {
      await approveBatch.mutateAsync(Array.from(selectedForBatch));
      setSelectedForBatch(new Set());
    } catch {
      // erro já exibido via toast no onError do hook
    }
  };

  if (error) {
    return (
      <Card className="m-6">
        <CardHeader>
          <CardTitle>Não foi possível carregar a fila</CardTitle>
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
      <div className="flex items-start justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold tracking-tight">Job Hub</h1>
          <p className="text-sm text-muted-foreground">
            Currículo gerado por IA, sempre com prévia antes de aprovar — nada
            é enviado sem revisão manual.
          </p>
        </div>
        <Button onClick={() => setNewApplicationOpen(true)}>
          <PlusIcon className="size-4" />
          Nova candidatura
        </Button>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Carregando…</p>
      ) : (
        <div className="flex snap-x snap-mandatory gap-4 overflow-x-auto scroll-smooth pb-2">
          {/* scroll-snap: cada coluna "encaixa" ao rolar, em vez de parar em
              qualquer ponto — a rolagem horizontal de 5-6 colunas fica mais
              previsível de navegar, tanto no trackpad quanto no mobile. */}
          <KanbanColumn
            title="Gerado"
            count={columns.GENERATED.length}
            emptyHint="Gere um currículo a partir de uma vaga pra começar."
          >
            {columns.GENERATED.map((application) => (
              <ApplicationCard
                key={application.id}
                application={application}
                onOpen={() => setSelectedApplicationId(application.id)}
                primaryAction={{
                  label: "Enviar",
                  onClick: () => submit.mutate(application.jobId),
                  loading: submit.isPending,
                }}
                onDiscard={() => discard.mutate(application.jobId)}
                discardLoading={discard.isPending}
              />
            ))}
          </KanbanColumn>

          <KanbanColumn
            title="Aguardando aprovação"
            count={columns.AWAITING_APPROVAL.length}
            emptyHint="Nada esperando revisão no momento."
            headerAction={
              selectedForBatch.size > 0 && (
                <Button
                  type="button"
                  size="sm"
                  variant="outline"
                  disabled={approveBatch.isPending}
                  onClick={handleApproveBatch}
                >
                  Aprovar {selectedForBatch.size}
                </Button>
              )
            }
          >
            {columns.AWAITING_APPROVAL.map((application) => (
              <ApplicationCard
                key={application.id}
                application={application}
                onOpen={() => setSelectedApplicationId(application.id)}
                primaryAction={{
                  label: "Aprovar",
                  onClick: () => approve.mutate(application.jobId),
                  loading: approve.isPending,
                }}
                onDiscard={() => discard.mutate(application.jobId)}
                discardLoading={discard.isPending}
                selectable
                selected={selectedForBatch.has(application.jobId)}
                onSelectChange={(checked) =>
                  toggleBatchSelection(application.jobId, checked)
                }
              />
            ))}
          </KanbanColumn>

          <KanbanColumn
            title="Aprovada"
            count={columns.APPROVED.length}
            emptyHint="Nenhuma candidatura aprovada ainda."
          >
            {columns.APPROVED.map((application) => (
              <ApplicationCard
                key={application.id}
                application={application}
                onOpen={() => setSelectedApplicationId(application.id)}
                primaryAction={{
                  label: "Marcar enviada",
                  onClick: () => markSent.mutate(application.jobId),
                  loading: markSent.isPending,
                }}
                onDiscard={() => discard.mutate(application.jobId)}
                discardLoading={discard.isPending}
              />
            ))}
          </KanbanColumn>

          <KanbanColumn
            title="Enviada"
            count={columns.SENT.length}
            emptyHint="Nenhuma candidatura enviada ainda — marque na coluna Aprovada depois de enviar por fora."
          >
            {columns.SENT.map((application) => (
              <ApplicationCard
                key={application.id}
                application={application}
                onOpen={() => setSelectedApplicationId(application.id)}
                primaryAction={{
                  label: "Marcar respondida",
                  onClick: () => markResponded.mutate(application.jobId),
                  loading: markResponded.isPending,
                }}
                onDiscard={() => discard.mutate(application.jobId)}
                discardLoading={discard.isPending}
              />
            ))}
          </KanbanColumn>

          <KanbanColumn
            title="Respondida"
            count={columns.RESPONDED.length}
            emptyHint="Nenhuma resposta de empresa registrada ainda."
          >
            {columns.RESPONDED.map((application) => (
              <ApplicationCard
                key={application.id}
                application={application}
                onOpen={() => setSelectedApplicationId(application.id)}
                onDiscard={() => discard.mutate(application.jobId)}
                discardLoading={discard.isPending}
              />
            ))}
          </KanbanColumn>

          {showDiscarded && (
            <KanbanColumn
              title="Descartada"
              count={columns.DISCARDED.length}
              emptyHint="Nenhuma candidatura descartada."
            >
              {columns.DISCARDED.map((application) => (
                // Sem onDiscard aqui: já está descartada, re-descartar não
                // muda nada — o botão de lixeira só confundia (parecia não
                // fazer nada ao clicar).
                <ApplicationCard
                  key={application.id}
                  application={application}
                  onOpen={() => setSelectedApplicationId(application.id)}
                />
              ))}
            </KanbanColumn>
          )}
        </div>
      )}

      <label className="flex w-fit items-center gap-2 text-sm text-muted-foreground">
        <Switch checked={showDiscarded} onCheckedChange={setShowDiscarded} />
        Mostrar descartadas
      </label>

      <NewApplicationDialog
        open={newApplicationOpen}
        onOpenChange={setNewApplicationOpen}
      />

      <ApplicationDetailSheet
        application={selectedApplication}
        open={!!selectedApplicationId}
        onOpenChange={(open) => !open && setSelectedApplicationId(undefined)}
      />
    </div>
  );
}
