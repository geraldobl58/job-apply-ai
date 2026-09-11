"use client";

import { useMutation } from "@tanstack/react-query";

import { postParseResumeAction } from "../actions/post-parse-resume-action";

export function useParseResume() {
  return useMutation({
    mutationFn: async (file: File) => {
      const formData = new FormData();
      formData.append("file", file);
      const result = await postParseResumeAction(formData);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
  });
}
