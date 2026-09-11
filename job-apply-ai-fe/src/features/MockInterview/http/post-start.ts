import { api } from "@/config/api";

import type { MockInterviewSession } from "../types";

export async function postStart(jobId: string): Promise<MockInterviewSession> {
  return api
    .post(`api/v1/mock-interview/${jobId}/start`)
    .json<MockInterviewSession>();
}
