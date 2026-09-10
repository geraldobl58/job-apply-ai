"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postApproveBatchAction } from "../actions/post-approve-batch-action";
import { APPLICATIONS_QUERY_KEY } from "./use-applications";

export function useApproveBatch() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (jobIds: string[]) => {
      const result = await postApproveBatchAction(jobIds);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: (result) => {
      if (result.failed.length === 0) {
        toast.success(`${result.approved.length} candidatura(s) aprovada(s).`);
      } else {
        toast.warning(
          `${result.approved.length} aprovada(s), ${result.failed.length} falharam.`,
        );
      }
      queryClient.invalidateQueries({ queryKey: APPLICATIONS_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
