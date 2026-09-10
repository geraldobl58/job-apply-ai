"use client";

import { useQuery } from "@tanstack/react-query";

import { getProfilesAction } from "../actions/get-profiles-action";

export const PROFILES_QUERY_KEY = ["profiles"] as const;

/**
 * App single-user: só existe um Profile de verdade. `profile` expõe o
 * primeiro (e único) registro direto, pra telas não precisarem lidar com
 * a lista crua.
 */
export function useProfiles() {
  const { data, isLoading, isFetching, error, refetch } = useQuery({
    queryKey: PROFILES_QUERY_KEY,
    queryFn: async () => {
      const result = await getProfilesAction();
      if (!result.success) throw new Error(result.message);
      return result.data;
    },
  });

  return {
    profiles: data ?? [],
    profile: data?.[0],
    isLoading,
    isFetching,
    error,
    refetch,
  };
}
