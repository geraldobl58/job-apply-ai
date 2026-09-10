import { api } from "@/config/api";

import type { JobSearchParams } from "../schemas/job-search-params";
import type { Job, PagedResponse } from "../types";

export async function getJobs(
  params: JobSearchParams,
): Promise<PagedResponse<Job>> {
  const searchParams: Record<string, string> = {
    page: String(params.page),
    size: String(params.size),
    sortBy: params.sortBy,
    direction: params.direction,
  };
  if (params.minScore !== undefined) {
    searchParams.minScore = String(params.minScore);
  }
  if (params.remoteOnly !== undefined) {
    searchParams.remoteOnly = String(params.remoteOnly);
  }
  if (params.saved !== undefined) {
    searchParams.saved = String(params.saved);
  }
  if (params.company) {
    searchParams.company = params.company;
  }
  if (params.location) {
    searchParams.location = params.location;
  }
  if (params.source) {
    searchParams.source = params.source;
  }
  if (params.workMode) {
    searchParams.workMode = params.workMode;
  }

  return api
    .get("api/v1/job", { searchParams })
    .json<PagedResponse<Job>>();
}
