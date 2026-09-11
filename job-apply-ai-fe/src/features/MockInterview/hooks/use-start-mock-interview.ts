"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postStartAction } from "../actions/post-start-action";
import type { MockInterviewSession } from "../types";
import { MOCK_INTERVIEW_SESSIONS_QUERY_KEY } from "./use-mock-interview-sessions";

export function useStartMockInterview() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (jobId: string) => {
      const result = await postStartAction(jobId);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: (session) => {
      toast.success("Perguntas geradas.");
      queryClient.setQueryData(
        [...MOCK_INTERVIEW_SESSIONS_QUERY_KEY, session.jobId],
        (current: MockInterviewSession[] | undefined) =>
          current ? [session, ...current] : [session],
      );
    },
    onError: (error) => toast.error(error.message),
  });
}
