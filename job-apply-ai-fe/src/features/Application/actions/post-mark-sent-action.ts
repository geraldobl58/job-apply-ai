"use server";

import { postMarkSent } from "../http/post-mark-sent";
import type { ActionResult, JobApplication } from "../types";

export async function postMarkSentAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postMarkSent(jobId);
    return { success: true, message: "Candidatura marcada como enviada.", data };
  } catch (error) {
    console.error("[Post Mark Sent Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
