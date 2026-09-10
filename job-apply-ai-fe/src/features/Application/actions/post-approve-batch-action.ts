"use server";

import { postApproveBatch } from "../http/post-approve-batch";
import type { ActionResult, BatchApprovalResult } from "../types";

export async function postApproveBatchAction(
  jobIds: string[],
): Promise<ActionResult<BatchApprovalResult>> {
  try {
    const data = await postApproveBatch(jobIds);
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Post Approve Batch Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
