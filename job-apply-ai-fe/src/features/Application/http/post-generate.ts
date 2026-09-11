import { api } from "@/config/api";

import type { JobApplication } from "../types";

export async function postGenerate(jobId: string): Promise<JobApplication> {
  // Gera currículo em PT e EN (2 chamadas à Claude, SPEC 30) — medido ~40s
  // num caso real, bem acima do timeout padrão de 15s do client `api`.
  return api
    .post(`api/v1/application/${jobId}/generate`, { timeout: 90_000 })
    .json<JobApplication>();
}
