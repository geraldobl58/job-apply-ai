"use client";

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
import { Textarea } from "@/components/ui/textarea";

import { useCreateProfile } from "../../hooks/use-create-profile";
import { useProfileForm } from "../../hooks/use-profile-form";
import { useUpdateProfile } from "../../hooks/use-update-profile";
import { fromProfilePayload } from "../../schemas/profile-form";
import type { Profile } from "../../types";
import { EducationFields } from "./EducationFields";
import { ExperienceFields } from "./ExperienceFields";
import { ImportResumeButton } from "./ImportResumeButton";

type ProfileFormProps = {
  profile?: Profile;
};

export function ProfileForm({ profile }: ProfileFormProps) {
  const {
    form,
    experienceFieldArray,
    educationFieldArray,
    emptyExperience,
    emptyEducation,
  } = useProfileForm(profile);
  const createProfile = useCreateProfile();
  const updateProfile = useUpdateProfile();

  const isSubmitting = createProfile.isPending || updateProfile.isPending;

  const onSubmit = form.handleSubmit(async (values) => {
    try {
      if (profile) {
        await updateProfile.mutateAsync({ id: profile.id, values });
      } else {
        await createProfile.mutateAsync(values);
      }
    } catch {
      // Erro já exibido via toast no onError dos hooks de mutation.
    }
  });

  return (
    <Form {...form}>
      <form onSubmit={onSubmit} className="flex flex-col gap-6">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between">
            <CardTitle>Dados pessoais</CardTitle>
            <ImportResumeButton
              onParsed={(payload) => form.reset(fromProfilePayload(payload))}
            />
          </CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <FormField
              control={form.control}
              name="name"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Nome</FormLabel>
                  <FormControl>
                    <Input {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="email"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Email</FormLabel>
                  <FormControl>
                    <Input type="email" {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="headline"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Headline</FormLabel>
                  <FormControl>
                    <Input {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="location"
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
              control={form.control}
              name="phone"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Telefone</FormLabel>
                  <FormControl>
                    <Input {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="linkedinUrl"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>LinkedIn</FormLabel>
                  <FormControl>
                    <Input {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="githubUrl"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>GitHub</FormLabel>
                  <FormControl>
                    <Input {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="portfolioUrl"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Portfólio</FormLabel>
                  <FormControl>
                    <Input {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="description"
              render={({ field }) => (
                <FormItem className="sm:col-span-2">
                  <FormLabel>Resumo</FormLabel>
                  <FormControl>
                    <Textarea rows={4} {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="skills"
              render={({ field }) => (
                <FormItem className="sm:col-span-2">
                  <FormLabel>Skills (uma por linha)</FormLabel>
                  <FormControl>
                    <Textarea
                      rows={4}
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
          </CardContent>
        </Card>

        <ExperienceFields
          control={form.control}
          fieldArray={experienceFieldArray}
          emptyExperience={emptyExperience}
        />

        <EducationFields
          control={form.control}
          fieldArray={educationFieldArray}
          emptyEducation={emptyEducation}
        />

        <Button type="submit" disabled={isSubmitting} className="w-fit">
          {profile ? "Salvar alterações" : "Criar perfil"}
        </Button>
      </form>
    </Form>
  );
}
