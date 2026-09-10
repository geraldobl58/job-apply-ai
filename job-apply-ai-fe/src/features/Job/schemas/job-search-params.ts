import { z } from "zod";

export const jobSortFieldOptions = [
  "CREATED_AT",
  "MATCH_SCORE",
  "POSTED_AT",
  "TITLE",
] as const;

export const sortDirectionOptions = ["ASC", "DESC"] as const;

export const jobSourceOptions = [
  "GREENHOUSE",
  "LEVER",
  "JOBOT",
  "VAGASPJ",
  "OSTRIDER",
  "GUN",
  "XTEAM",
  "ARC",
  "UPWORK",
  "WELLFOUND",
  "MANUAL",
] as const;

export const workModeOptions = ["REMOTE", "HYBRID", "ONSITE"] as const;

/**
 * `minScore` ausente = backend aplica o limiar atual do MatchRule (ver
 * GET /api/v1/job no ProfileController). Por isso fica opcional aqui: "sem
 * filtro" tem um significado diferente de "0%".
 */
export const jobSearchParamsSchema = z.object({
  minScore: z.number().int().min(0).max(100).optional(),
  remoteOnly: z.boolean().optional(),
  saved: z.boolean().optional(),
  company: z.string().optional(),
  location: z.string().optional(),
  source: z.enum(jobSourceOptions).optional(),
  workMode: z.enum(workModeOptions).optional(),
  page: z.number().int().min(0).default(0),
  size: z.number().int().min(1).max(100).default(20),
  sortBy: z.enum(jobSortFieldOptions).default("CREATED_AT"),
  direction: z.enum(sortDirectionOptions).default("DESC"),
});

export type JobSearchParams = z.infer<typeof jobSearchParamsSchema>;
