"use server";

import { postStart } from "../http/post-start";
import type { ActionResult, MockInterviewSession } from "../types";

export async function postStartAction(
  jobId: string,
): Promise<ActionResult<MockInterviewSession>> {
  try {
    const data = await postStart(jobId);
    return { success: true, message: "Sessão criada.", data };
  } catch (error) {
    console.error("[Post Start Mock Interview Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
