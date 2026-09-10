"use server";

import { putProfile } from "../http/put-profile";
import {
  profileFormSchema,
  toProfilePayload,
} from "../schemas/profile-form";
import type { ActionResult, Profile } from "../types";

export async function putProfileAction(
  id: string,
  input: unknown,
): Promise<ActionResult<Profile>> {
  const parsed = profileFormSchema.safeParse(input);
  if (!parsed.success) {
    return { success: false, message: "Dados inválidos" };
  }

  try {
    const data = await putProfile(id, toProfilePayload(parsed.data));
    return { success: true, message: "Perfil atualizado.", data };
  } catch (error) {
    console.error("[Put Profile Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
