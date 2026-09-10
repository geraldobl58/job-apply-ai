"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";

import { putProfileAction } from "../actions/put-profile-action";
import type { ProfileFormValues } from "../schemas/profile-form";
import { PROFILES_QUERY_KEY } from "./use-profiles";

type UpdateProfileInput = {
  id: string;
  values: ProfileFormValues;
};

export function useUpdateProfile() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ id, values }: UpdateProfileInput) => {
      const result = await putProfileAction(id, values);
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
    onSuccess: () => {
      toast.success("Perfil atualizado com sucesso.");
      queryClient.invalidateQueries({ queryKey: PROFILES_QUERY_KEY });
    },
    onError: (error) => toast.error(error.message),
  });
}
