import { z } from "zod";

export const answerMockInterviewFormSchema = z.object({
  answers: z
    .array(z.string().min(1, "Resposta obrigatória"))
    .length(5, "São necessárias exatamente 5 respostas"),
});

export type AnswerMockInterviewFormValues = z.infer<
  typeof answerMockInterviewFormSchema
>;
