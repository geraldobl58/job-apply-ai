"use server";

import { postProfile } from "../http/post-profile";
import {
  profileFormSchema,
  toProfilePayload,
} from "../schemas/profile-form";
import type { ActionResult, Profile } from "../types";

export async function postProfileAction(
  input: unknown,
): Promise<ActionResult<Profile>> {
  const parsed = profileFormSchema.safeParse(input);
  if (!parsed.success) {
    return { success: false, message: "Dados inválidos" };
  }

  try {
    const data = await postProfile(toProfilePayload(parsed.data));
    return { success: true, message: "Perfil criado.", data };
  } catch (error) {
    console.error("[Post Profile Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
