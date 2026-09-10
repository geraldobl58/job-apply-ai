"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postDiscardAction } from "../actions/post-discard-action";
import { APPLICATIONS_QUERY_KEY } from "./use-applications";

export function useDiscardApplication() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (jobId: string) => {
      const result = await postDiscardAction(jobId);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Candidatura descartada.");
      queryClient.invalidateQueries({ queryKey: APPLICATIONS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
