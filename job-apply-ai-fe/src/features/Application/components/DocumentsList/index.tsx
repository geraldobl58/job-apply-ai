"use client";

import { useState } from "react";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

import { useApplications } from "../../hooks/use-applications";
import { ApplicationDetailSheet } from "../JobHub/ApplicationDetailSheet";
import { DocumentCard } from "./DocumentCard";

type DocumentsListProps = {
  title: string;
  description: string;
  docType: "resume" | "coverLetter";
  emptyHint: string;
};

export function DocumentsList({
  title,
  description,
  docType,
  emptyHint,
}: DocumentsListProps) {
  const { applications, isLoading, error, refetch } = useApplications({
    page: 0,
    size: 100,
    sortBy: "UPDATED_AT",
    direction: "DESC",
  });
  const [selectedApplicationId, setSelectedApplicationId] = useState<string>();

  const documents = applications.filter(
    (application) =>
      application.status !== "DISCARDED" &&
      (docType === "resume"
        ? application.resumeContent !== null
        : application.coverLetterContent !== null),
  );
  const selectedApplication = applications.find(
    (application) => application.id === selectedApplicationId,
  );

  if (error) {
    return (
      <Card className="m-6">
        <CardHeader>
          <CardTitle>Não foi possível carregar</CardTitle>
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
      <div>
        <h1 className="text-2xl font-extrabold tracking-tight">{title}</h1>
        <p className="text-sm text-muted-foreground">{description}</p>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Carregando…</p>
      ) : documents.length === 0 ? (
        <p className="text-sm text-muted-foreground">{emptyHint}</p>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {documents.map((application) => (
            <DocumentCard
              key={application.id}
              application={application}
              docType={docType}
              onOpen={() => setSelectedApplicationId(application.id)}
            />
          ))}
        </div>
      )}

      <ApplicationDetailSheet
        application={selectedApplication}
        open={!!selectedApplicationId}
        onOpenChange={(open) => !open && setSelectedApplicationId(undefined)}
      />
    </div>
  );
}
