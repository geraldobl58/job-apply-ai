import { api } from "@/config/api";

import type { MatchResult } from "../types";

export async function postRecalculateScores(): Promise<MatchResult> {
  return api.post("api/v1/job/match").json<MatchResult>();
}
