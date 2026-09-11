"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postAnswerAction } from "../actions/post-answer-action";
import type { AnswerMockInterviewFormValues } from "../schemas/answer-mock-interview-form";
import type { MockInterviewSession } from "../types";
import { MOCK_INTERVIEW_SESSIONS_QUERY_KEY } from "./use-mock-interview-sessions";

type AnswerMockInterviewInput = {
  sessionId: string;
  values: AnswerMockInterviewFormValues;
};

export function useAnswerMockInterview() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ sessionId, values }: AnswerMockInterviewInput) => {
      const result = await postAnswerAction(sessionId, values);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: (session) => {
      toast.success("Feedback gerado pra cada resposta.");
      queryClient.setQueryData(
        [...MOCK_INTERVIEW_SESSIONS_QUERY_KEY, session.jobId],
        (current: MockInterviewSession[] | undefined) =>
          current?.map((item) => (item.id === session.id ? session : item)) ?? [session],
      );
    },
    onError: (error) => toast.error(error.message),
  });
}
