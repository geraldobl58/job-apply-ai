"use server";

import { postGenerate } from "../http/post-generate";
import type { ActionResult, JobApplication } from "../types";

export async function postGenerateAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postGenerate(jobId);
    return { success: true, message: "Currículo gerado.", data };
  } catch (error) {
    console.error("[Post Generate Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
