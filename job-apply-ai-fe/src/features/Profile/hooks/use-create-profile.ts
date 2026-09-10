"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { postProfileAction } from "../actions/post-profile-action";
import type { ProfileFormValues } from "../schemas/profile-form";
import { PROFILES_QUERY_KEY } from "./use-profiles";

export function useCreateProfile() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (values: ProfileFormValues) => {
      const result = await postProfileAction(values);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Perfil criado com sucesso.");
      queryClient.invalidateQueries({ queryKey: PROFILES_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
