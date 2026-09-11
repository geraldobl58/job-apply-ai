"use client";

import { DownloadIcon, RefreshCwIcon, SparklesIcon } from "lucide-react";

import { API_URL } from "@/config/api";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Separator } from "@/components/ui/separator";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetFooter,
  SheetHeader,
  SheetTitle,
} from "@/components/ui/sheet";
import { useJob } from "@/features/Job/hooks/use-job";

import { useApproveApplication } from "../../hooks/use-approve-application";
import { useDiscardApplication } from "../../hooks/use-discard-application";
import { useGenerateApplication } from "../../hooks/use-generate-application";
import { useGenerateCoverLetter } from "../../hooks/use-generate-cover-letter";
import { useMarkResponded } from "../../hooks/use-mark-responded";
import { useMarkSent } from "../../hooks/use-mark-sent";
import { useSubmitApplication } from "../../hooks/use-submit-application";
import { JOB_APPLICATION_STATUS_LABEL, type JobApplication } from "../../types";

function formatDateTime(value: string) {
  return new Date(value).toLocaleString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

type ApplicationDetailSheetProps = {
  application?: JobApplication;
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function ApplicationDetailSheet({
  application,
  open,
  onOpenChange,
}: ApplicationDetailSheetProps) {
  const { job } = useJob(application?.jobId ?? "");
  const generateResume = useGenerateApplication();
  const generateCoverLetter = useGenerateCoverLetter();
  const submit = useSubmitApplication();
  const approve = useApproveApplication();
  const markSent = useMarkSent();
  const markResponded = useMarkResponded();
  const discard = useDiscardApplication();

  if (!application) {
    return null;
  }

  const jobId = application.jobId;
  const isDiscarded = application.status === "DISCARDED";

  return (
    <Sheet open={open} onOpenChange={onOpenChange}>
      <SheetContent className="w-full gap-0 overflow-y-auto sm:max-w-lg">
        <SheetHeader>
          <SheetTitle>{job?.title ?? "Candidatura"}</SheetTitle>
          <SheetDescription>{job?.company}</SheetDescription>
          <Badge variant="secondary" className="w-fit">
            {JOB_APPLICATION_STATUS_LABEL[application.status]}
          </Badge>
          {(application.sentAt || application.respondedAt) && (
            <div className="flex flex-col gap-0.5 text-xs text-muted-foreground">
              {application.sentAt && (
                <span>Enviada em {formatDateTime(application.sentAt)}</span>
              )}
              {application.respondedAt && (
                <span>Respondida em {formatDateTime(application.respondedAt)}</span>
              )}
            </div>
          )}
        </SheetHeader>

        <div className="flex flex-col gap-5 px-4 pb-4">
          {application.atsWarnings.length > 0 && (
            <div className="rounded-lg border border-amber-200 bg-amber-50 p-3 text-xs text-amber-800">
              <div className="mb-1 font-semibold">Avisos de checklist ATS</div>
              <ul className="list-disc space-y-0.5 pl-4">
                {application.atsWarnings.map((warning) => (
                  <li key={warning}>{warning}</li>
                ))}
              </ul>
            </div>
          )}

          <section className="flex flex-col gap-2">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold">Currículo</h3>
              <div className="flex gap-1.5">
                <Button
                  type="button"
                  size="sm"
                  variant="outline"
                  disabled={generateResume.isPending}
                  onClick={() => generateResume.mutate(jobId)}
                >
                  {application.resumeContent ? (
                    <RefreshCwIcon className="size-3.5" />
                  ) : (
                    <SparklesIcon className="size-3.5" />
                  )}
                  {application.resumeContent ? "Regerar" : "Gerar"}
                </Button>
                <Button type="button" size="sm" variant="outline" asChild>
                  <a href={`${API_URL}/api/v1/application/${jobId}/resume.docx`}>
                    <DownloadIcon className="size-3.5" />
                    .docx
                  </a>
                </Button>
              </div>
            </div>

            {application.resumeContent ? (
              <div className="flex flex-col gap-3 text-sm">
                <div>
                  <div className="font-semibold">{application.resumeContent.headline}</div>
                  <p className="mt-1 text-muted-foreground">
                    {application.resumeContent.summary}
                  </p>
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {application.resumeContent.skills.map((skill) => (
                    <Badge key={skill} variant="outline">
                      {skill}
                    </Badge>
                  ))}
                </div>

                {application.resumeContent.experiences.map((experience) => (
                  <div key={`${experience.company}-${experience.title}`}>
                    <div className="font-medium">
                      {experience.title} · {experience.company}
                    </div>
                    <div className="text-xs text-muted-foreground">
                      {experience.startDate} – {experience.endDate}
                    </div>
                    <ul className="mt-1 list-disc space-y-0.5 pl-4 text-muted-foreground">
                      {experience.bullets.map((bullet) => (
                        <li key={bullet}>{bullet}</li>
                      ))}
                    </ul>
                  </div>
                ))}

                {application.resumeContent.educations.map((education) => (
                  <div key={`${education.institution}-${education.degree}`}>
                    <div className="font-medium">{education.degree}</div>
                    <div className="text-xs text-muted-foreground">
                      {education.institution} · {education.period}
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">
                Ainda não foi gerado nenhum currículo pra essa vaga.
              </p>
            )}
          </section>

          <Separator />

          <section className="flex flex-col gap-2">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold">Carta de apresentação</h3>
              <div className="flex gap-1.5">
                <Button
                  type="button"
                  size="sm"
                  variant="outline"
                  disabled={generateCoverLetter.isPending || !application.resumeContent}
                  onClick={() => generateCoverLetter.mutate(jobId)}
                >
                  {application.coverLetterContent ? (
                    <RefreshCwIcon className="size-3.5" />
                  ) : (
                    <SparklesIcon className="size-3.5" />
                  )}
                  {application.coverLetterContent ? "Regerar" : "Gerar"}
                </Button>
                {application.coverLetterContent && (
                  <Button type="button" size="sm" variant="outline" asChild>
                    <a href={`${API_URL}/api/v1/application/${jobId}/cover-letter.docx`}>
                      <DownloadIcon className="size-3.5" />
                      .docx
                    </a>
                  </Button>
                )}
              </div>
            </div>

            {application.coverLetterContent ? (
              <div className="flex flex-col gap-2 text-sm text-muted-foreground">
                {application.coverLetterContent.paragraphs.map((paragraph, index) => (
                  <p key={index}>{paragraph}</p>
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">
                Ainda não foi gerada nenhuma carta pra essa vaga.
              </p>
            )}
          </section>
        </div>

        <SheetFooter className="flex-row flex-wrap gap-2 border-t pt-4">
          {application.status === "GENERATED" && (
            <Button
              type="button"
              className="flex-1"
              disabled={submit.isPending}
              onClick={() => submit.mutate(jobId)}
            >
              Enviar pra aprovação
            </Button>
          )}
          {application.status === "AWAITING_APPROVAL" && (
            <Button
              type="button"
              className="flex-1"
              disabled={approve.isPending}
              onClick={() => approve.mutate(jobId)}
            >
              Aprovar
            </Button>
          )}
          {application.status === "APPROVED" && (
            <Button
              type="button"
              className="flex-1"
              disabled={markSent.isPending}
              onClick={() => markSent.mutate(jobId)}
            >
              Marcar como enviada
            </Button>
          )}
          {application.status === "SENT" && (
            <Button
              type="button"
              className="flex-1"
              disabled={markResponded.isPending}
              onClick={() => markResponded.mutate(jobId)}
            >
              Marcar como respondida
            </Button>
          )}
          {!isDiscarded && (
            <Button
              type="button"
              variant="outline"
              disabled={discard.isPending}
              onClick={() => discard.mutate(jobId)}
            >
              Descartar
            </Button>
          )}
        </SheetFooter>
      </SheetContent>
    </Sheet>
  );
}
