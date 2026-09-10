"use server";

import { postRecalculateScores } from "../http/post-recalculate-scores";
import type { ActionResult, MatchResult } from "../types";

export async function postRecalculateScoresAction(): Promise<
  ActionResult<MatchResult>
> {
  try {
    const data = await postRecalculateScores();
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Post Recalculate Scores Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
