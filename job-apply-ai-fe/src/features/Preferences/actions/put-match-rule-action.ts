"use server";

import { putMatchRule } from "../http/put-match-rule";
import { matchRuleFormSchema } from "../schemas/match-rule-form";
import type { ActionResult, MatchRule } from "../types";

export async function putMatchRuleAction(
  input: unknown,
): Promise<ActionResult<MatchRule>> {
  const parsed = matchRuleFormSchema.safeParse(input);
  if (!parsed.success) {
    return { success: false, message: "Dados inválidos" };
  }

  try {
    const data = await putMatchRule(parsed.data.thresholdPercentage);
    return { success: true, message: "Preferências salvas.", data };
  } catch (error) {
    console.error("[Put Match Rule Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
