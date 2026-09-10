import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postGenerate(jobId: string): Promise<JobApplication> {
  return api
    .post(`api/v1/application/${jobId}/generate`)
    .json<JobApplication>();
}
