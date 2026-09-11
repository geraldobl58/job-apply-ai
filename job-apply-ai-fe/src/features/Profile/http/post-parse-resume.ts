import { api } from "@/config/api";

import type { ProfilePayload } from "../types";

export async function postParseResume(file: File): Promise<ProfilePayload> {
  const formData = new FormData();
  formData.append("file", file);

  // Extrair um currículo de PDF passa pela Claude API e pode levar bem mais
  // que o timeout padrão de 15s do client `api` (medido ~21s num currículo
  // real de 3 páginas) — por isso o timeout é sobrescrito aqui.
  return api
    .post("api/v1/profile/parse-resume", { body: formData, timeout: 60_000 })
    .json<ProfilePayload>();
}
