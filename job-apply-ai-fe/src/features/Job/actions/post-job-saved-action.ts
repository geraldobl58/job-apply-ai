"use server";

import { postJobSaved } from "../http/post-job-saved";
import type { ActionResult, Job } from "../types";

export async function postJobSavedAction(
  id: string,
): Promise<ActionResult<Job>> {
  try {
    const data = await postJobSaved(id);
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Post Job Saved Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
