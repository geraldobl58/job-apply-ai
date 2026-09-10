"use client";

import { useQuery } from "@tanstack/react-query";

import { getJobAction } from "../actions/get-job-action";

export function useJob(id: string) {
  const { data, isLoading, error } = useQuery({
    queryKey: ["jobs", "detail", id],
    queryFn: async () => {
      const result = await getJobAction(id);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    enabled: !!id,
  });

  return { job: data, isLoading, error };
}
