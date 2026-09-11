"use client";

import { Button } from "@/components/ui/button";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import { Textarea } from "@/components/ui/textarea";

import { useAnswerMockInterview } from "../../hooks/use-answer-mock-interview";
import { useAnswerMockInterviewForm } from "../../hooks/use-answer-mock-interview-form";
import type { MockInterviewSession } from "../../types";

type AnswerFormProps = {
  session: MockInterviewSession;
};

/** Componente remontado por `key={session.id}` no pai — cada sessão tem seu próprio form limpo. */
export function AnswerForm({ session }: AnswerFormProps) {
  const form = useAnswerMockInterviewForm();
  const answerMockInterview = useAnswerMockInterview();

  const onSubmit = form.handleSubmit((values) => {
    answerMockInterview.mutate({ sessionId: session.id, values });
  });

  return (
    <Form {...form}>
      <form onSubmit={onSubmit} className="flex flex-col gap-5">
        {session.questions.map((item, index) => (
          <FormField
            key={index}
            control={form.control}
            name={`answers.${index}`}
            render={({ field }) => (
              <FormItem>
                <FormLabel className="font-medium text-foreground">
                  {index + 1}. {item.question}
                </FormLabel>
                <FormControl>
                  <Textarea rows={3} placeholder="Sua resposta…" {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
        ))}

        <Button type="submit" disabled={answerMockInterview.isPending} className="w-fit">
          Enviar respostas
        </Button>
      </form>
    </Form>
  );
}
