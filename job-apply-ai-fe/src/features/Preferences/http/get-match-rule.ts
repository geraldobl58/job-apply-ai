import { api } from "@/config/api";

import type { MatchRule } from "../types";

export async function getMatchRule(): Promise<MatchRule> {
  return api.get("api/v1/match-rule").json<MatchRule>();
}
