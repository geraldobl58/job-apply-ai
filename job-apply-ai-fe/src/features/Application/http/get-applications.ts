import { api } from "@/config/api";

import type { ApplicationSearchParams } from "../schemas/application-search-params";
import type { JobApplication, PagedResponse } from "../types";

export async function getApplications(
  params: ApplicationSearchParams,
): Promise<PagedResponse<JobApplication>> {
  const searchParams: Record<string, string> = {
    page: String(params.page),
    size: String(params.size),
    sortBy: params.sortBy,
    direction: params.direction,
  };
  if (params.status) {
    searchParams.status = params.status;
  }

  return api
    .get("api/v1/application", { searchParams })
    .json<PagedResponse<JobApplication>>();
}
