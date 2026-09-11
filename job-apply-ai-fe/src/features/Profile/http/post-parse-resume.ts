import { api } from "@/config/api";

import type { ProfilePayload } from "../types";

export async function postParseResume(file: File): Promise<ProfilePayload> {
  const formData = new FormData();
  formData.append("file", file);

  return api
    .post("api/v1/profile/parse-resume", { body: formData })
    .json<ProfilePayload>();
}
