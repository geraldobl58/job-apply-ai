export type JobApplicationStatus =
  | "GENERATED"
  | "AWAITING_APPROVAL"
  | "APPROVED"
  | "SENT"
  | "RESPONDED"
  | "DISCARDED";

export const JOB_APPLICATION_STATUS_LABEL: Record<JobApplicationStatus, string> = {
  GENERATED: "Gerado",
  AWAITING_APPROVAL: "Aguardando aprovação",
  APPROVED: "Aprovada",
  SENT: "Enviada",
  RESPONDED: "Respondida",
  DISCARDED: "Descartada",
};

export type ResumeExperience = {
  title: string;
  company: string;
  startDate: string;
  endDate: string;
  bullets: string[];
};

export type ResumeEducation = {
  institution: string;
  degree: string;
  period: string;
};

export type ResumeContent = {
  headline: string;
  summary: string;
  skills: string[];
  experiences: ResumeExperience[];
  educations: ResumeEducation[];
};

export type CoverLetterContent = {
  paragraphs: string[];
};

export type ResumeLanguage = "PT" | "EN";

export type JobApplication = {
  id: string;
  jobId: string;
  status: JobApplicationStatus;
  resumeContentPt: ResumeContent | null;
  resumeContentEn: ResumeContent | null;
  coverLetterContentPt: CoverLetterContent | null;
  coverLetterContentEn: CoverLetterContent | null;
  atsWarnings: string[];
  sentAt: string | null;
  respondedAt: string | null;
  createdAt: string;
  updatedAt: string;
};

export type PagedResponse<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
};

export type BatchApprovalError = {
  jobId: string;
  reason: string;
};

export type BatchApprovalResult = {
  approved: string[];
  failed: BatchApprovalError[];
};

export type ActionResult<T> =
  | { success: true; message: string; data: T }
  | { success: false; message: string };
