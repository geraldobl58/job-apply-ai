"use server";

import { postParseResume } from "../http/post-parse-resume";
import type { ActionResult, ProfilePayload } from "../types";

export async function postParseResumeAction(
  formData: FormData,
): Promise<ActionResult<ProfilePayload>> {
  const file = formData.get("file");
  if (!(file instanceof File) || file.size === 0) {
    return { success: false, message: "Nenhum arquivo enviado" };
  }
  if (file.type !== "application/pdf") {
    return { success: false, message: "Envie um arquivo PDF" };
  }

  try {
    const data = await postParseResume(file);
    return { success: true, message: "Currículo importado.", data };
  } catch (error) {
    console.error("[Post Parse Resume Action Error]", error);
    return {
      success: false,
      message: error instanceof Error ? error.message : "Erro inesperado",
    };
  }
}
