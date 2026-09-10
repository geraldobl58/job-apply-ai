"use server";

import { getJobs } from "../http/get-jobs";
import { jobSearchParamsSchema } from "../schemas/job-search-params";
import type { ActionResult, Job, PagedResponse } from "../types";

export async function getJobsAction(
  input: unknown,
): Promise<ActionResult<PagedResponse<Job>>> {
  const parsed = jobSearchParamsSchema.safeParse(input);
  if (!parsed.success) {
    return { success: false, message: "Filtros inválidos" };
  }

  try {
    const data = await getJobs(parsed.data);
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Get Jobs Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
