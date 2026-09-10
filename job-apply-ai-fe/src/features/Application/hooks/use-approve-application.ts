"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postApproveAction } from "../actions/post-approve-action";
import { APPLICATIONS_QUERY_KEY } from "./use-applications";

export function useApproveApplication() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (jobId: string) => {
      const result = await postApproveAction(jobId);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Candidatura aprovada.");
      queryClient.invalidateQueries({ queryKey: APPLICATIONS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
