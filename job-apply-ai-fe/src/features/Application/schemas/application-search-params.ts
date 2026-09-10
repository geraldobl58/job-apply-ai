import { z } from "zod";

/**
 * COLLECTED nunca é persistida (ver JobApplicationStatus no backend — a
 * ausência de JobApplication pra um Job já significa "coletada, sem
 * currículo gerado"), então não entra como filtro válido aqui.
 */
export const jobApplicationStatusOptions = [
  "GENERATED",
  "AWAITING_APPROVAL",
  "APPROVED",
  "SENT",
  "RESPONDED",
  "DISCARDED",
] as const;

export const jobApplicationSortFieldOptions = [
  "CREATED_AT",
  "UPDATED_AT",
  "STATUS",
] as const;

export const sortDirectionOptions = ["ASC", "DESC"] as const;

export const applicationSearchParamsSchema = z.object({
  status: z.enum(jobApplicationStatusOptions).optional(),
  page: z.number().int().min(0).default(0),
  size: z.number().int().min(1).max(200).default(100),
  sortBy: z.enum(jobApplicationSortFieldOptions).default("CREATED_AT"),
  direction: z.enum(sortDirectionOptions).default("DESC"),
});

export type ApplicationSearchParams = z.infer<
  typeof applicationSearchParamsSchema
>;
