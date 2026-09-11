"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";

import {
  answerMockInterviewFormSchema,
  type AnswerMockInterviewFormValues,
} from "../schemas/answer-mock-interview-form";

export function useAnswerMockInterviewForm() {
  return useForm<AnswerMockInterviewFormValues>({
    resolver: zodResolver(answerMockInterviewFormSchema),
    defaultValues: { answers: ["", "", "", "", ""] },
  });
}
