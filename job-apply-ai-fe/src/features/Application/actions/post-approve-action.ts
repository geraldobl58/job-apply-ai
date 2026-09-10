"use server";

import { postApprove } from "../http/post-approve";
import type { ActionResult, JobApplication } from "../types";

export async function postApproveAction(
  jobId: string,
): Promise<ActionResult<JobApplication>> {
  try {
    const data = await postApprove(jobId);
    return { success: true, message: "Candidatura aprovada.", data };
  } catch (error) {
    console.error("[Post Approve Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
