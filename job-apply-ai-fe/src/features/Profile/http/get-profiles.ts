import { api } from "@/config/api";

import type { Profile } from "../types";

export async function getProfiles(): Promise<Profile[]> {
  return api.get("api/v1/profile").json<Profile[]>();
}
