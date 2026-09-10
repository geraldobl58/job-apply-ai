import { api } from "@/config/api";

import type { Job } from "../types";

export async function getJob(id: string): Promise<Job> {
  return api.get(`api/v1/job/${id}`).json<Job>();
}
