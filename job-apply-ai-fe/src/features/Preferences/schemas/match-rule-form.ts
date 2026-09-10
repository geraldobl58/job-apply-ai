import { z } from "zod";

export const matchRuleFormSchema = z.object({
  thresholdPercentage: z
    .number({ error: "Limiar é obrigatório" })
    .int("Limiar precisa ser um número inteiro")
    .min(0, "Limiar mínimo é 0%")
    .max(100, "Limiar máximo é 100%"),
});

export type MatchRuleFormValues = z.infer<typeof matchRuleFormSchema>;
