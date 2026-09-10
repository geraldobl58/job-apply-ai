import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postDiscard(jobId: string): Promise<JobApplication> {
  return api
    .post(`api/v1/application/${jobId}/discard`)
    .json<JobApplication>();
}
