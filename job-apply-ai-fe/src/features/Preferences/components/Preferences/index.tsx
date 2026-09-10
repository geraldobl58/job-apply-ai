"use client";

import { RefreshCwIcon } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { useRecalculateScores } from "@/features/Job/hooks/use-recalculate-scores";

import { useMatchRule } from "../../hooks/use-match-rule";
import { useMatchRuleForm } from "../../hooks/use-match-rule-form";
import { useUpdateMatchRule } from "../../hooks/use-update-match-rule";

export function Preferences() {
  const { matchRule, isLoading, error, refetch } = useMatchRule();
  const form = useMatchRuleForm(matchRule);
  const updateMatchRule = useUpdateMatchRule();
  const recalculateScores = useRecalculateScores();

  const onSubmit = form.handleSubmit((values) => {
    updateMatchRule.mutate(values);
  });

  if (error) {
    return (
      <Card className="m-6">
        <CardHeader>
          <CardTitle>Não foi possível carregar as preferências</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col gap-4">
          <p className="text-sm text-muted-foreground">{error.message}</p>
          <Button className="w-fit" onClick={() => refetch()}>
            Tentar novamente
          </Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <div className="flex flex-col gap-4 p-6">
      <div>
        <h1 className="text-2xl font-extrabold tracking-tight">Preferências</h1>
        <p className="text-sm text-muted-foreground">
          Limiar de compatibilidade usado pra pontuar e filtrar as vagas
          coletadas.
        </p>
      </div>

      <Card className="max-w-lg">
        <CardHeader>
          <CardTitle>Limiar de match</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <Skeleton className="h-10 w-full" />
          ) : (
            <Form {...form}>
              <form onSubmit={onSubmit} className="flex flex-col gap-4">
                <FormField
                  control={form.control}
                  name="thresholdPercentage"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Percentual mínimo de skills em comum (%)</FormLabel>
                      <FormControl>
                        <Input
                          type="number"
                          min={0}
                          max={100}
                          {...field}
                          value={field.value ?? ""}
                          onChange={(event) =>
                            field.onChange(Number(event.target.value))
                          }
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <div className="flex gap-2.5">
                  <Button type="submit" disabled={updateMatchRule.isPending}>
                    Salvar
                  </Button>
                  <Button
                    type="button"
                    variant="outline"
                    disabled={recalculateScores.isPending}
                    onClick={() => recalculateScores.mutate()}
                  >
                    <RefreshCwIcon className="size-4" />
                    Recalcular scores agora
                  </Button>
                </div>
              </form>
            </Form>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
