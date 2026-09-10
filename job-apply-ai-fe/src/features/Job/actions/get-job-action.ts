"use server";

import { getJob } from "../http/get-job";
import type { ActionResult, Job } from "../types";

export async function getJobAction(id: string): Promise<ActionResult<Job>> {
  try {
    const data = await getJob(id);
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Get Job Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
