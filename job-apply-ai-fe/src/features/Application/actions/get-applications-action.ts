"use server";

import { getApplications } from "../http/get-applications";
import { applicationSearchParamsSchema } from "../schemas/application-search-params";
import type { ActionResult, JobApplication, PagedResponse } from "../types";

export async function getApplicationsAction(
  input: unknown,
): Promise<ActionResult<PagedResponse<JobApplication>>> {
  const parsed = applicationSearchParamsSchema.safeParse(input);
  if (!parsed.success) {
    return { success: false, message: "Filtros inválidos" };
  }

  try {
    const data = await getApplications(parsed.data);
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Get Applications Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
