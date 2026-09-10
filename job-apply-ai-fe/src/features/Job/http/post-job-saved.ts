import { api } from "@/config/api";

import type { Job } from "../types";

export async function postJobSaved(id: string): Promise<Job> {
  return api.post(`api/v1/job/${id}/saved`).json<Job>();
}
