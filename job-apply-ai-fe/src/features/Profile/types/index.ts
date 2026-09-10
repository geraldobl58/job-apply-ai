export type WorkMode = "REMOTE" | "HYBRID" | "ONSITE";

export type Experience = {
  id: string;
  title: string;
  company: string;
  location: string | null;
  workMode: WorkMode | null;
  startDate: string;
  endDate: string | null;
  current: boolean;
  duration: string;
  responsibilities: string[];
};

export type Education = {
  id: string;
  institution: string;
  degree: string;
  fieldOfStudy: string | null;
  startDate: string | null;
  endDate: string | null;
  inProgress: boolean;
  description: string | null;
};

export type Profile = {
  id: string;
  name: string;
  email: string;
  headline: string | null;
  location: string | null;
  phone: string | null;
  linkedinUrl: string | null;
  githubUrl: string | null;
  portfolioUrl: string | null;
  description: string;
  skills: string[];
  experiences: Experience[];
  educations: Education[];
  createdAt: string;
  updatedAt: string;
};

export type ExperiencePayload = {
  title: string;
  company: string;
  location?: string;
  workMode?: WorkMode;
  startDate: string;
  endDate?: string;
  responsibilities: string[];
};

export type EducationPayload = {
  institution: string;
  degree: string;
  fieldOfStudy?: string;
  startDate?: string;
  endDate?: string;
  inProgress: boolean;
  description?: string;
};

export type ProfilePayload = {
  name: string;
  email: string;
  headline?: string;
  location?: string;
  phone?: string;
  linkedinUrl?: string;
  githubUrl?: string;
  portfolioUrl?: string;
  description: string;
  skills: string[];
  experiences: ExperiencePayload[];
  educations: EducationPayload[];
};

export type ActionResult<T> =
  | { success: true; message: string; data: T }
  | { success: false; message: string };
