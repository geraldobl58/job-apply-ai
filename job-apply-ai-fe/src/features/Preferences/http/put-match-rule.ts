import { api } from "@/config/api";

import type { MatchRule } from "../types";

export async function putMatchRule(thresholdPercentage: number): Promise<MatchRule> {
  return api
    .put("api/v1/match-rule", { json: { thresholdPercentage } })
    .json<MatchRule>();
}
