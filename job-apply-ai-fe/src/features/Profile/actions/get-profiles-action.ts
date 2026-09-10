"use server";

import { getProfiles } from "../http/get-profiles";
import type { ActionResult, Profile } from "../types";

export async function getProfilesAction(): Promise<ActionResult<Profile[]>> {
  try {
    const data = await getProfiles();
    return { success: true, message: "Sucesso", data };
  } catch (error) {
    console.error("[Get Profiles Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
