import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postApprove(jobId: string): Promise<JobApplication> {
  return api
    .post(`api/v1/application/${jobId}/approve`)
    .json<JobApplication>();
}
