"use client";

import { useQuery } from "@tanstack/react-query";

import { getJobsAction } from "../actions/get-jobs-action";
import type { JobSearchParams } from "../schemas/job-search-params";

export const JOBS_QUERY_KEY = ["jobs"] as const;

export function useJobs(params: JobSearchParams) {
  const { data, isLoading, isFetching, error, refetch } = useQuery({
    queryKey: [...JOBS_QUERY_KEY, params],
    queryFn: async () => {
      const result = await getJobsAction(params);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    placeholderData: (previousData) => previousData,
  });

  return {
    jobs: data?.content ?? [],
    page: data,
    isLoading,
    isFetching,
    error,
    refetch,
  };
}
