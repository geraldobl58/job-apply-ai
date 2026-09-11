import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postMarkResponded(jobId: string): Promise<JobApplication> {
  return api
    .post(`api/v1/application/${jobId}/mark-responded`)
    .json<JobApplication>();
}
