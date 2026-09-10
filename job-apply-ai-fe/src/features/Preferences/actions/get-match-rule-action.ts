"use server";

import { getMatchRule } from "../http/get-match-rule";
import type { ActionResult, MatchRule } from "../types";

export async function getMatchRuleAction(): Promise<ActionResult<MatchRule>> {
  try {
    const data = await getMatchRule();
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Get Match Rule Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
