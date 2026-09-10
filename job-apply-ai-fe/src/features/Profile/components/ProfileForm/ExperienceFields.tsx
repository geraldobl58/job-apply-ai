"use client";

import { PlusIcon, TrashIcon } from "lucide-react";
import type { Control, UseFieldArrayReturn } from "react-hook-form";
import { useWatch } from "react-hook-form";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Checkbox } from "@/components/ui/checkbox";
import {
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Textarea } from "@/components/ui/textarea";

import type {
  ExperienceFormValues,
  ProfileFormValues,
} from "../../schemas/profile-form";

type ExperienceFieldsProps = {
  control: Control<ProfileFormValues>;
  fieldArray: UseFieldArrayReturn<ProfileFormValues, "experiences">;
  emptyExperience: ExperienceFormValues;
};

export function ExperienceFields({
  control,
  fieldArray,
  emptyExperience,
}: ExperienceFieldsProps) {
  const { fields, append, remove } = fieldArray;

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <CardTitle>Experiências</CardTitle>
        <Button
          type="button"
          variant="outline"
          size="sm"
          onClick={() => append(emptyExperience)}
        >
          <PlusIcon className="size-4" />
          Adicionar experiência
        </Button>
      </CardHeader>
      <CardContent className="flex flex-col gap-6">
        {fields.map((item, index) => (
          <div
            key={item.id}
            className="flex flex-col gap-4 rounded-lg border p-4"
          >
            <div className="flex items-center justify-between">
              <span className="text-sm font-medium text-muted-foreground">
                Experiência {index + 1}
              </span>
              {fields.length > 1 && (
                <Button
                  type="button"
                  variant="ghost"
                  size="icon"
                  onClick={() => remove(index)}
                >
                  <TrashIcon className="size-4" />
                </Button>
              )}
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <FormField
                control={control}
                name={`experiences.${index}.title`}
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Cargo</FormLabel>
                    <FormControl>
                      <Input {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={control}
                name={`experiences.${index}.company`}
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Empresa</FormLabel>
                    <FormControl>
                      <Input {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={control}
                name={`experiences.${index}.location`}
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Localização</FormLabel>
                    <FormControl>
                      <Input {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={control}
                name={`experiences.${index}.workMode`}
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Modalidade</FormLabel>
                    <Select
                      value={field.value ?? ""}
                      onValueChange={field.onChange}
                    >
                      <FormControl>
                        <SelectTrigger className="w-full">
                          <SelectValue placeholder="Selecione" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        <SelectItem value="REMOTE">Remoto</SelectItem>
                        <SelectItem value="HYBRID">Híbrido</SelectItem>
                        <SelectItem value="ONSITE">Presencial</SelectItem>
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={control}
                name={`experiences.${index}.startDate`}
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Início</FormLabel>
                    <FormControl>
                      <Input type="date" {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <FormField
                control={control}
                name={`experiences.${index}.current`}
                render={({ field }) => (
                  <FormItem className="flex flex-row items-center gap-2 self-end">
                    <FormControl>
                      <Checkbox
                        checked={field.value}
                        onCheckedChange={(checked) =>
                          field.onChange(checked === true)
                        }
                      />
                    </FormControl>
                    <FormLabel className="!mt-0">Emprego atual</FormLabel>
                  </FormItem>
                )}
              />
              <ExperienceEndDateField control={control} index={index} />
            </div>

            <FormField
              control={control}
              name={`experiences.${index}.responsibilities`}
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Responsabilidades (uma por linha)</FormLabel>
                  <FormControl>
                    <Textarea
                      rows={3}
                      value={field.value.join("\n")}
                      onChange={(event) =>
                        field.onChange(event.target.value.split("\n"))
                      }
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
          </div>
        ))}
      </CardContent>
    </Card>
  );
}

/**
 * Isolado num componente próprio porque precisa de useWatch("current") pra
 * desabilitar a data de término — chamar esse hook direto dentro do
 * .map de cima violaria as rules of hooks (a lista muda de tamanho quando
 * append/remove roda).
 */
function ExperienceEndDateField({
  control,
  index,
}: {
  control: Control<ProfileFormValues>;
  index: number;
}) {
  const current = useWatch({ control, name: `experiences.${index}.current` });

  return (
    <FormField
      control={control}
      name={`experiences.${index}.endDate`}
      render={({ field }) => (
        <FormItem>
          <FormLabel>Término</FormLabel>
          <FormControl>
            <Input type="date" disabled={current} {...field} />
          </FormControl>
          <FormMessage />
        </FormItem>
      )}
    />
  );
}
