import { z } from "zod";

import type { ProfilePayload } from "../types";

export const workModeOptions = ["REMOTE", "HYBRID", "ONSITE"] as const;

export const experienceFormSchema = z
  .object({
    title: z.string().min(1, "Cargo é obrigatório"),
    company: z.string().min(1, "Empresa é obrigatória"),
    location: z.string().optional(),
    workMode: z.enum(workModeOptions).optional(),
    startDate: z.string().min(1, "Data de início é obrigatória"),
    endDate: z.string().optional(),
    current: z.boolean(),
    responsibilities: z
      .array(z.string().min(1, "Responsabilidade não pode ser vazia"))
      .min(1, "Adicione ao menos uma responsabilidade"),
  })
  .refine((value) => value.current || !!value.endDate, {
    message: "Informe a data de término ou marque como emprego atual",
    path: ["endDate"],
  });

export const educationFormSchema = z.object({
  institution: z.string().min(1, "Instituição é obrigatória"),
  degree: z.string().min(1, "Grau é obrigatório"),
  fieldOfStudy: z.string().optional(),
  startDate: z.string().optional(),
  endDate: z.string().optional(),
  inProgress: z.boolean(),
  description: z.string().optional(),
});

export const profileFormSchema = z.object({
  name: z.string().min(1, "Nome é obrigatório"),
  email: z.string().min(1, "Email é obrigatório").email("Email inválido"),
  headline: z.string().optional(),
  location: z.string().optional(),
  phone: z.string().optional(),
  linkedinUrl: z.string().optional(),
  githubUrl: z.string().optional(),
  portfolioUrl: z.string().optional(),
  description: z.string().min(1, "Descrição é obrigatória"),
  skills: z
    .array(z.string().min(1, "Skill não pode ser vazia"))
    .min(1, "Adicione ao menos uma skill"),
  experiences: z
    .array(experienceFormSchema)
    .min(1, "Adicione ao menos uma experiência"),
  educations: z
    .array(educationFormSchema)
    .min(1, "Adicione ao menos uma formação"),
});

export type ExperienceFormValues = z.infer<typeof experienceFormSchema>;
export type EducationFormValues = z.infer<typeof educationFormSchema>;
export type ProfileFormValues = z.infer<typeof profileFormSchema>;

/**
 * `current` só existe do lado do form (checkbox) — o backend deriva "emprego
 * atual" de `endDate == null` (ver ExperienceRequestDTO). Aqui é onde essa
 * tradução acontece, uma vez só, antes de qualquer chamada http/.
 */
export function toProfilePayload(values: ProfileFormValues): ProfilePayload {
  return {
    name: values.name,
    email: values.email,
    headline: values.headline || undefined,
    location: values.location || undefined,
    phone: values.phone || undefined,
    linkedinUrl: values.linkedinUrl || undefined,
    githubUrl: values.githubUrl || undefined,
    portfolioUrl: values.portfolioUrl || undefined,
    description: values.description,
    skills: values.skills.filter((skill) => skill.trim().length > 0),
    experiences: values.experiences.map((experience) => ({
      title: experience.title,
      company: experience.company,
      location: experience.location || undefined,
      workMode: experience.workMode,
      startDate: experience.startDate,
      endDate: experience.current
        ? undefined
        : experience.endDate || undefined,
      responsibilities: experience.responsibilities.filter(
        (responsibility) => responsibility.trim().length > 0,
      ),
    })),
    educations: values.educations.map((education) => ({
      institution: education.institution,
      degree: education.degree,
      fieldOfStudy: education.fieldOfStudy || undefined,
      startDate: education.startDate || undefined,
      endDate: education.endDate || undefined,
      inProgress: education.inProgress,
      description: education.description || undefined,
    })),
  };
}

/**
 * Inverso de `toProfilePayload` — usado quando o backend devolve um
 * `ProfilePayload` já pronto (parse de currículo em PDF, SPEC 25) e o form
 * precisa ser populado com ele via `form.reset(...)`. `current` é derivado
 * de `endDate` ausente, mesma regra do backend (ver ExperienceResponseDTO).
 */
export function fromProfilePayload(payload: ProfilePayload): ProfileFormValues {
  return {
    name: payload.name ?? "",
    email: payload.email ?? "",
    headline: payload.headline ?? "",
    location: payload.location ?? "",
    phone: payload.phone ?? "",
    linkedinUrl: payload.linkedinUrl ?? "",
    githubUrl: payload.githubUrl ?? "",
    portfolioUrl: payload.portfolioUrl ?? "",
    description: payload.description ?? "",
    skills: payload.skills?.length ? payload.skills : [""],
    experiences: payload.experiences?.length
      ? payload.experiences.map((experience) => ({
          title: experience.title ?? "",
          company: experience.company ?? "",
          location: experience.location ?? "",
          workMode: experience.workMode ?? undefined,
          startDate: experience.startDate ?? "",
          endDate: experience.endDate ?? "",
          current: !experience.endDate,
          responsibilities: experience.responsibilities?.length
            ? experience.responsibilities
            : [""],
        }))
      : [
          {
            title: "",
            company: "",
            location: "",
            workMode: undefined,
            startDate: "",
            endDate: "",
            current: false,
            responsibilities: [""],
          },
        ],
    educations: payload.educations?.length
      ? payload.educations.map((education) => ({
          institution: education.institution ?? "",
          degree: education.degree ?? "",
          fieldOfStudy: education.fieldOfStudy ?? "",
          startDate: education.startDate ?? "",
          endDate: education.endDate ?? "",
          inProgress: education.inProgress ?? false,
          description: education.description ?? "",
        }))
      : [
          {
            institution: "",
            degree: "",
            fieldOfStudy: "",
            startDate: "",
            endDate: "",
            inProgress: false,
            description: "",
          },
        ],
  };
}
