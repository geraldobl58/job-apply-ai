export type JobSource =
  | "GREENHOUSE"
  | "LEVER"
  | "JOBOT"
  | "VAGASPJ"
  | "OSTRIDER"
  | "GUN"
  | "XTEAM"
  | "ARC"
  | "UPWORK"
  | "WELLFOUND"
  | "MANUAL";

export type WorkMode = "REMOTE" | "HYBRID" | "ONSITE";

export type Job = {
  id: string;
  title: string;
  company: string;
  description: string;
  url: string;
  source: JobSource;
  externalId: string | null;
  location: string | null;
  workMode: WorkMode | null;
  postedAt: string | null;
  matchScore: number | null;
  remoteEligibleLatam: boolean | null;
  saved: boolean;
  createdAt: string;
  updatedAt: string;
};

/** Subconjunto do envelope de `Page<T>` do Spring que a UI realmente usa. */
export type PagedResponse<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
};

export type MatchResult = {
  updated: number;
};

export type ActionResult<T> =
  | { success: true; message: string; data: T }
  | { success: false; message: string };
