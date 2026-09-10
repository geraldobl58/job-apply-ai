"use server";

import { postGenerateCoverLetter } from "../http/post-generate-cover-letter";
import type { ActionResult, JobApplication } from "../types";

export async function postGenerateCoverLetterAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postGenerateCoverLetter(jobId);
    return { success: true, message: "Carta de apresentação gerada.", data };
  } catch (error) {
    console.error("[Post Generate Cover Letter Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
