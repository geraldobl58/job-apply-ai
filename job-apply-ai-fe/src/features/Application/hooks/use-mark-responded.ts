"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postMarkRespondedAction } from "../actions/post-mark-responded-action";
import { APPLICATIONS_QUERY_KEY } from "./use-applications";

export function useMarkResponded() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (jobId: string) => {
      const result = await postMarkRespondedAction(jobId);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Candidatura marcada como respondida.");
      queryClient.invalidateQueries({ queryKey: APPLICATIONS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
