"use client";

import { useQuery } from "@tanstack/react-query";

import { getSessionsByJobAction } from "../actions/get-sessions-by-job-action";

export const MOCK_INTERVIEW_SESSIONS_QUERY_KEY = ["mock-interview-sessions"] as const;

export function useMockInterviewSessions(jobId?: string) {
  const { data, isLoading, error, refetch } = useQuery({
    queryKey: [...MOCK_INTERVIEW_SESSIONS_QUERY_KEY, jobId],
    queryFn: async () => {
      const result = await getSessionsByJobAction(jobId as string);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    enabled: !!jobId,
  });

  return { sessions: data ?? [], isLoading, error, refetch };
}
