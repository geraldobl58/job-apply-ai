"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postRecalculateScoresAction } from "../actions/post-recalculate-scores-action";
import { JOBS_QUERY_KEY } from "./use-jobs";

export function useRecalculateScores() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async () => {
      const result = await postRecalculateScoresAction();
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: (data) => {
      toast.success(`${data.updated} vaga(s) recalculada(s).`);
      queryClient.invalidateQueries({ queryKey: JOBS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
