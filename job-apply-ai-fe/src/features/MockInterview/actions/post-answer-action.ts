"use server";

import { postAnswer } from "../http/post-answer";
import { answerMockInterviewFormSchema } from "../schemas/answer-mock-interview-form";
import type { ActionResult, MockInterviewSession } from "../types";

export async function postAnswerAction(
  sessionId: string,
  input: unknown,
): Promise<ActionResult<MockInterviewSession>> {
  const parsed = answerMockInterviewFormSchema.safeParse(input);
  if (!parsed.success) {
    return { success: false, message: "Respostas inválidas" };
  }

  try {
    const data = await postAnswer(sessionId, parsed.data.answers);
    return { success: true, message: "Feedback gerado.", data };
  } catch (error) {
    console.error("[Post Answer Mock Interview Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
