import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postGenerateCoverLetter(
  jobId: string,
): Promise<JobApplication> {
  return api
    .post(`api/v1/application/${jobId}/generate-cover-letter`)
    .json<JobApplication>();
}
