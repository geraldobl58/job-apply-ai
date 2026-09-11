"use server";

import { getSessionsByJob } from "../http/get-sessions-by-job";
import type { ActionResult, MockInterviewSession } from "../types";

export async function getSessionsByJobAction(
  jobId: string,
): Promise<ActionResult<MockInterviewSession[]>> {
  try {
    const data = await getSessionsByJob(jobId);
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Get Sessions By Job Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
