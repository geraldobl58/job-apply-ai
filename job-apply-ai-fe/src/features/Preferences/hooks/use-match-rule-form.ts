"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";

import {
  type MatchRuleFormValues,
  matchRuleFormSchema,
} from "../schemas/match-rule-form";
import type { MatchRule } from "../types";

export function useMatchRuleForm(matchRule?: MatchRule) {
  return useForm<MatchRuleFormValues>({
    resolver: zodResolver(matchRuleFormSchema),
    values: matchRule ? { thresholdPercentage: matchRule.thresholdPercentage } : undefined,
  });
}
