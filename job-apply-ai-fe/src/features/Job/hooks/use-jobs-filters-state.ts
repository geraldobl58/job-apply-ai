"use client";

import { useCallback, useEffect } from "react";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { useForm, useWatch } from "react-hook-form";

import type { JobSource, WorkMode } from "../types";

type FiltersFormValues = {
  company: string;
  location: string;
};

/**
 * Filtros sincronizados na URL (mesmo padrão de `usePatientsFiltersState` no
 * SKILLS.md) — `company`/`location` têm debounce porque disparam busca a
 * cada tecla, os demais atualizam a URL na hora porque são seleções
 * discretas.
 */
export function useJobsFiltersState() {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  const page = Number(searchParams.get("page") ?? "0");
  const company = searchParams.get("company") ?? "";
  const location = searchParams.get("location") ?? "";
  const workMode = (searchParams.get("workMode") as WorkMode | null) ?? undefined;
  const source = (searchParams.get("source") as JobSource | null) ?? undefined;
  const savedOnly = searchParams.get("saved") === "true";
  const remoteOnly = searchParams.get("remoteOnly") === "true";
  const minScoreParam = searchParams.get("minScore");
  const minScore = minScoreParam ? Number(minScoreParam) : undefined;

  const { control, reset } = useForm<FiltersFormValues>({
    defaultValues: { company, location },
  });
  const watchedCompany = useWatch({ control, name: "company" });
  const watchedLocation = useWatch({ control, name: "location" });

  const updateParams = useCallback(
    (updates: Record<string, string | null>) => {
      const params = new URLSearchParams(searchParams.toString());
      Object.entries(updates).forEach(([key, value]) => {
        if (value === null || value === "") params.delete(key);
        else params.set(key, value);
      });
      router.replace(`${pathname}?${params.toString()}`);
    },
    [searchParams, pathname, router],
  );

  useEffect(() => {
    const handler = setTimeout(() => {
      if (watchedCompany !== company || watchedLocation !== location) {
        updateParams({
          company: watchedCompany ?? "",
          location: watchedLocation ?? "",
          page: "0",
        });
      }
    }, 500);
    return () => clearTimeout(handler);
  }, [watchedCompany, watchedLocation, company, location, updateParams]);

  return {
    control,
    page,
    company,
    location,
    workMode,
    source,
    savedOnly,
    remoteOnly,
    minScore,
    setWorkMode: (value: WorkMode | "all") =>
      updateParams({ workMode: value === "all" ? null : value, page: "0" }),
    setSource: (value: JobSource | "all") =>
      updateParams({ source: value === "all" ? null : value, page: "0" }),
    setSavedOnly: (value: boolean) =>
      updateParams({ saved: value ? "true" : null, page: "0" }),
    setRemoteOnly: (value: boolean) =>
      updateParams({ remoteOnly: value ? "true" : null, page: "0" }),
    setMinScore: (value: string) =>
      updateParams({ minScore: value || null, page: "0" }),
    setPage: (value: number) => updateParams({ page: String(value) }),
    clearFilters: () => {
      reset({ company: "", location: "" });
      updateParams({
        company: null,
        location: null,
        workMode: null,
        source: null,
        saved: null,
        remoteOnly: null,
        minScore: null,
        page: "0",
      });
    },
  };
}
