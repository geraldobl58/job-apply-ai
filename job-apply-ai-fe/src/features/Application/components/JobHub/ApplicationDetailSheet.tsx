"use client";

import { useState } from "react";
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
import {
  JOB_APPLICATION_STATUS_LABEL,
  type JobApplication,
  type ResumeLanguage,
} from "../../types";

function LanguageToggle({
  value,
  onChange,
}: {
  value: ResumeLanguage;
  onChange: (language: ResumeLanguage) => void;
}) {
  return (
    <div className="inline-flex rounded-md border p-0.5">
      {(["PT", "EN"] as const).map((language) => (
        <Button
          key={language}
          type="button"
          size="sm"
          variant={value === language ? "default" : "ghost"}
          className="h-6 px-2 text-xs"
          onClick={() => onChange(language)}
        >
          {language}
        </Button>
      ))}
    </div>
  );
}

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
  const [language, setLanguage] = useState<ResumeLanguage>("PT");

  if (!application) {
    return null;
  }

  const jobId = application.jobId;
  const isDiscarded = application.status === "DISCARDED";
  const resumeContent =
    language === "EN" ? application.resumeContentEn : application.resumeContentPt;
  const coverLetterContent =
    language === "EN" ? application.coverLetterContentEn : application.coverLetterContentPt;
  const hasResume = !!(application.resumeContentPt || application.resumeContentEn);
  const hasCoverLetter = !!(
    application.coverLetterContentPt || application.coverLetterContentEn
  );

  return (
    <Sheet open={open} onOpenChange={onOpenChange}>
      <SheetContent className="w-full gap-0 overflow-y-auto sm:max-w-lg">
        <SheetHeader>
          <SheetTitle>{job?.title ?? "Candidatura"}</SheetTitle>
          <SheetDescription>{job?.company}</SheetDescription>
          <div className="flex items-center gap-2">
            <Badge variant="secondary" className="w-fit">
              {JOB_APPLICATION_STATUS_LABEL[application.status]}
            </Badge>
            {(hasResume || hasCoverLetter) && (
              <LanguageToggle value={language} onChange={setLanguage} />
            )}
          </div>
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
                  {hasResume ? (
                    <RefreshCwIcon className="size-3.5" />
                  ) : (
                    <SparklesIcon className="size-3.5" />
                  )}
                  {hasResume ? "Regerar" : "Gerar"}
                </Button>
                {resumeContent && (
                  <Button type="button" size="sm" variant="outline" asChild>
                    <a
                      href={`${API_URL}/api/v1/application/${jobId}/resume.docx?lang=${language}`}
                    >
                      <DownloadIcon className="size-3.5" />
                      .docx
                    </a>
                  </Button>
                )}
              </div>
            </div>

            {resumeContent ? (
              <div className="flex flex-col gap-3 text-sm">
                <div>
                  <div className="font-semibold">{resumeContent.headline}</div>
                  <p className="mt-1 text-muted-foreground">{resumeContent.summary}</p>
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {resumeContent.skills.map((skill) => (
                    <Badge key={skill} variant="outline">
                      {skill}
                    </Badge>
                  ))}
                </div>

                {resumeContent.experiences.map((experience) => (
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

                {resumeContent.educations.map((education) => (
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
                {hasResume
                  ? `Ainda não foi gerado currículo em ${language} pra essa vaga — regere pra criar as duas versões.`
                  : "Ainda não foi gerado nenhum currículo pra essa vaga."}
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
                  disabled={generateCoverLetter.isPending || !hasResume}
                  onClick={() => generateCoverLetter.mutate(jobId)}
                >
                  {hasCoverLetter ? (
                    <RefreshCwIcon className="size-3.5" />
                  ) : (
                    <SparklesIcon className="size-3.5" />
                  )}
                  {hasCoverLetter ? "Regerar" : "Gerar"}
                </Button>
                {coverLetterContent && (
                  <Button type="button" size="sm" variant="outline" asChild>
                    <a
                      href={`${API_URL}/api/v1/application/${jobId}/cover-letter.docx?lang=${language}`}
                    >
                      <DownloadIcon className="size-3.5" />
                      .docx
                    </a>
                  </Button>
                )}
              </div>
            </div>

            {coverLetterContent ? (
              <div className="flex flex-col gap-2 text-sm text-muted-foreground">
                {coverLetterContent.paragraphs.map((paragraph, index) => (
                  <p key={index}>{paragraph}</p>
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">
                {hasCoverLetter
                  ? `Ainda não foi gerada carta em ${language} pra essa vaga — regere pra criar as duas versões.`
                  : "Ainda não foi gerada nenhuma carta pra essa vaga."}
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
