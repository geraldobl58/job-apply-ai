import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postGenerateCoverLetter(
  jobId: string,
): Promise<JobApplication> {
  // Mesmo motivo do postGenerate: 2 chamadas à Claude (PT+EN, SPEC 30).
  return api
    .post(`api/v1/application/${jobId}/generate-cover-letter`, { timeout: 90_000 })
    .json<JobApplication>();
}
