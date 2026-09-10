"use client";

import { useQuery } from "@tanstack/react-query";

import { getMatchRuleAction } from "../actions/get-match-rule-action";

export const MATCH_RULE_QUERY_KEY = ["match-rule"] as const;

export function useMatchRule() {
  const { data, isLoading, error, refetch } = useQuery({
    queryKey: MATCH_RULE_QUERY_KEY,
    queryFn: async () => {
      const result = await getMatchRuleAction();
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
  });

  return { matchRule: data, isLoading, error, refetch };
}
