"use server";

import { postDiscard } from "../http/post-discard";
import type { ActionResult, JobApplication } from "../types";

export async function postDiscardAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postDiscard(jobId);
    return { success: true, message: "Candidatura descartada.", data };
  } catch (error) {
    console.error("[Post Discard Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
