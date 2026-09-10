"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useFieldArray, useForm } from "react-hook-form";

import {
  type EducationFormValues,
  type ExperienceFormValues,
  type ProfileFormValues,
  profileFormSchema,
} from "../schemas/profile-form";
import type { Profile } from "../types";

const emptyExperience: ExperienceFormValues = {
  title: "",
  company: "",
  location: "",
  workMode: undefined,
  startDate: "",
  endDate: "",
  current: false,
  responsibilities: [""],
};

const emptyEducation: EducationFormValues = {
  institution: "",
  degree: "",
  fieldOfStudy: "",
  startDate: "",
  endDate: "",
  inProgress: false,
  description: "",
};

function toFormValues(profile?: Profile): ProfileFormValues {
  if (!profile) {
    return {
      name: "",
      email: "",
      headline: "",
      location: "",
      phone: "",
      linkedinUrl: "",
      githubUrl: "",
      portfolioUrl: "",
      description: "",
      skills: [""],
      experiences: [emptyExperience],
      educations: [emptyEducation],
    };
  }

  return {
    name: profile.name,
    email: profile.email,
    headline: profile.headline ?? "",
    location: profile.location ?? "",
    phone: profile.phone ?? "",
    linkedinUrl: profile.linkedinUrl ?? "",
    githubUrl: profile.githubUrl ?? "",
    portfolioUrl: profile.portfolioUrl ?? "",
    description: profile.description,
    skills: profile.skills,
    experiences: profile.experiences.map((experience) => ({
      title: experience.title,
      company: experience.company,
      location: experience.location ?? "",
      workMode: experience.workMode ?? undefined,
      startDate: experience.startDate,
      endDate: experience.endDate ?? "",
      current: experience.current,
      responsibilities: experience.responsibilities,
    })),
    educations: profile.educations.map((education) => ({
      institution: education.institution,
      degree: education.degree,
      fieldOfStudy: education.fieldOfStudy ?? "",
      startDate: education.startDate ?? "",
      endDate: education.endDate ?? "",
      inProgress: education.inProgress,
      description: education.description ?? "",
    })),
  };
}

/**
 * `profile` só é lido no mount (defaultValues) — o orquestrador
 * (components/Profile) só renderiza o form depois que a query resolve,
 * então não existe cenário de `profile` chegar depois do form já montado.
 */
export function useProfileForm(profile?: Profile) {
  const form = useForm<ProfileFormValues>({
    resolver: zodResolver(profileFormSchema),
    defaultValues: toFormValues(profile),
  });

  const experienceFieldArray = useFieldArray({
    control: form.control,
    name: "experiences",
  });

  const educationFieldArray = useFieldArray({
    control: form.control,
    name: "educations",
  });

  return {
    form,
    experienceFieldArray,
    educationFieldArray,
    emptyExperience,
    emptyEducation,
  };
}
