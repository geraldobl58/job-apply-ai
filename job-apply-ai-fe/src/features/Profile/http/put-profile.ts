import { api } from "@/config/api";

import type { Profile, ProfilePayload } from "../types";

export async function putProfile(
  id: string,
  payload: ProfilePayload,
): Promise<Profile> {
  return api.put(`api/v1/profile/${id}`, { json: payload }).json<Profile>();
}
