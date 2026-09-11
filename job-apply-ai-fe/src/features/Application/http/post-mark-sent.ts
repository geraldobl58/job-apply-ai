import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postMarkSent(jobId: string): Promise<JobApplication> {
  return api
    .post(`api/v1/application/${jobId}/mark-sent`)
    .json<JobApplication>();
}
