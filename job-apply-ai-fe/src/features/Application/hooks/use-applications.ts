"use client";

import { useQuery } from "@tanstack/react-query";

import { getApplicationsAction } from "../actions/get-applications-action";
import type { ApplicationSearchParams } from "../schemas/application-search-params";

export const APPLICATIONS_QUERY_KEY = ["applications"] as const;

export function useApplications(params: ApplicationSearchParams) {
  const { data, isLoading, isFetching, error, refetch } = useQuery({
    queryKey: [...APPLICATIONS_QUERY_KEY, params],
    queryFn: async () => {
      const result = await getApplicationsAction(params);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
  });

  return {
    applications: data?.content ?? [],
    page: data,
    isLoading,
    isFetching,
    error,
    refetch,
  };
}
