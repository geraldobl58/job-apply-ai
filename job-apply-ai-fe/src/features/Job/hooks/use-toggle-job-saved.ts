"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postJobSavedAction } from "../actions/post-job-saved-action";
import { JOBS_QUERY_KEY } from "./use-jobs";

export function useToggleJobSaved() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (id: string) => {
      const result = await postJobSavedAction(id);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: (job) => {
      toast.success(job.saved ? "Vaga salva." : "Vaga removida dos salvos.");
      queryClient.invalidateQueries({ queryKey: JOBS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
