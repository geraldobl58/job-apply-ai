"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postMarkSentAction } from "../actions/post-mark-sent-action";
import { APPLICATIONS_QUERY_KEY } from "./use-applications";

export function useMarkSent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (jobId: string) => {
      const result = await postMarkSentAction(jobId);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Candidatura marcada como enviada.");
      queryClient.invalidateQueries({ queryKey: APPLICATIONS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
