"use server";

import { postMarkResponded } from "../http/post-mark-responded";
import type { ActionResult, JobApplication } from "../types";

export async function postMarkRespondedAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postMarkResponded(jobId);
    return { success: true, message: "Candidatura marcada como respondida.", data };
  } catch (error) {
    console.error("[Post Mark Responded Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
