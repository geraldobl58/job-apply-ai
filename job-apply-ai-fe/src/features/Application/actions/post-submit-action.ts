"use server";

import { postSubmit } from "../http/post-submit";
import type { ActionResult, JobApplication } from "../types";

export async function postSubmitAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postSubmit(jobId);
    return { success: true, message: "Enviada pra aprovação.", data };
  } catch (error) {
    console.error("[Post Submit Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
