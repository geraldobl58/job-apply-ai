"use client";

import Link from "next/link";
import { ArrowRightIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useApplications } from "@/features/Application/hooks/use-applications";
import { useJobs } from "@/features/Job/hooks/use-jobs";
import { useProfiles } from "@/features/Profile/hooks/use-profiles";

import { RecentActivityRow } from "./RecentActivityRow";
import { StatCard } from "./StatCard";

export function DashboardOverview() {
  const { profile, isLoading: isLoadingProfile } = useProfiles();
  // minScore: 0 explícito — sem isso o backend aplica o limiar do MatchRule
  // por default, e "Vagas coletadas" mostraria só as que passam do filtro,
  // não o total real coletado.
  const { page: allJobsPage, isLoading: isLoadingJobs } = useJobs({
    page: 0,
    size: 1,
    sortBy: "CREATED_AT",
    direction: "DESC",
    minScore: 0,
  });
  const { page: savedJobsPage, isLoading: isLoadingSaved } = useJobs({
    page: 0,
    size: 1,
    sortBy: "CREATED_AT",
    direction: "DESC",
    saved: true,
    minScore: 0,
  });
  const { applications, isLoading: isLoadingApplications } = useApplications({
    page: 0,
    size: 100,
    sortBy: "UPDATED_AT",
    direction: "DESC",
  });

  const awaitingApproval = applications.filter(
    (application) => application.status === "AWAITING_APPROVAL",
  ).length;
  const approved = applications.filter(
    (application) => application.status === "APPROVED",
  ).length;
  const recent = applications.slice(0, 5);

  return (
    <div className="flex flex-col gap-4 p-6">
      <div>
        <h1 className="text-2xl font-extrabold tracking-tight">Dashboard</h1>
        <p className="text-sm text-muted-foreground">
          Visão geral da coleta de vagas e da fila de candidaturas.
        </p>
      </div>

      {!isLoadingProfile && !profile && (
        <Card className="border-primary/30 bg-primary/5">
          <CardContent className="flex items-center justify-between gap-4 py-4">
            <div>
              <div className="font-semibold">Cadastre seu perfil pra começar</div>
              <p className="text-sm text-muted-foreground">
                O perfil é a base do matching — sem ele nenhuma vaga recebe score.
              </p>
            </div>
            <Button asChild>
              <Link href="/dashboard/profile">
                Ir pro perfil
                <ArrowRightIcon className="size-4" />
              </Link>
            </Button>
          </CardContent>
        </Card>
      )}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          label="Vagas coletadas"
          value={allJobsPage?.totalElements ?? 0}
          isLoading={isLoadingJobs}
        />
        <StatCard
          label="Vagas salvas"
          value={savedJobsPage?.totalElements ?? 0}
          isLoading={isLoadingSaved}
        />
        <StatCard
          label="Aguardando aprovação"
          value={awaitingApproval}
          isLoading={isLoadingApplications}
        />
        <StatCard label="Aprovadas" value={approved} isLoading={isLoadingApplications} />
      </div>

      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Atividade recente</CardTitle>
          <Link
            href="/dashboard/applications"
            className="text-sm font-medium text-primary hover:underline"
          >
            Ver tudo
          </Link>
        </CardHeader>
        <CardContent>
          {isLoadingApplications ? (
            <p className="text-sm text-muted-foreground">Carregando…</p>
          ) : recent.length === 0 ? (
            <p className="text-sm text-muted-foreground">
              Nenhuma candidatura gerada ainda. Comece pela busca de vagas.
            </p>
          ) : (
            <div className="flex flex-col">
              {recent.map((application) => (
                <RecentActivityRow key={application.id} application={application} />
              ))}
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
