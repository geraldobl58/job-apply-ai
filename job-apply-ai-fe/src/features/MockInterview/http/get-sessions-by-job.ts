import { api } from "@/config/api";

import type { MockInterviewSession } from "../types";

export async function getSessionsByJob(jobId: string): Promise<MockInterviewSession[]> {
  return api.get(`api/v1/mock-interview/${jobId}`).json<MockInterviewSession[]>();
}
