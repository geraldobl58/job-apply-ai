"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { putMatchRuleAction } from "../actions/put-match-rule-action";
import type { MatchRuleFormValues } from "../schemas/match-rule-form";
import { MATCH_RULE_QUERY_KEY } from "./use-match-rule";

export function useUpdateMatchRule() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (values: MatchRuleFormValues) => {
      const result = await putMatchRuleAction(values);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Preferências salvas.");
      queryClient.invalidateQueries({ queryKey: MATCH_RULE_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
