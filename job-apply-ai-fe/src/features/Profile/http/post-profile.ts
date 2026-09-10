import { api } from "@/config/api";

import type { Profile, ProfilePayload } from "../types";

export async function postProfile(payload: ProfilePayload): Promise<Profile> {
  return api.post("api/v1/profile", { json: payload }).json<Profile>();
}
