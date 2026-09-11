import { api } from "@/config/api";

import type { MockInterviewSession } from "../types";

export async function postAnswer(
  sessionId: string,
  answers: string[],
): Promise<MockInterviewSession> {
  return api
    .post(`api/v1/mock-interview/session/${sessionId}/answer`, { json: { answers } })
    .json<MockInterviewSession>();
}
