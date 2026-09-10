"use client";

import { MapPinIcon, SearchIcon, XIcon } from "lucide-react";
import { Controller, type Control } from "react-hook-form";

import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";

import { jobSourceOptions, workModeOptions } from "../../schemas/job-search-params";
import type { JobSource, WorkMode } from "../../types";

type FiltersFormValues = { company: string; location: string };

type JobFiltersProps = {
  control: Control<FiltersFormValues>;
  workMode?: WorkMode;
  source?: JobSource;
  savedOnly: boolean;
  remoteOnly: boolean;
  minScore?: number;
  /** true nas Vagas Salvas: o filtro já vem travado em saved=true pela página. */
  hideSavedToggle?: boolean;
  onWorkModeChange: (value: WorkMode | "all") => void;
  onSourceChange: (value: JobSource | "all") => void;
  onSavedOnlyChange: (value: boolean) => void;
  onRemoteOnlyChange: (value: boolean) => void;
  onMinScoreChange: (value: string) => void;
  onClear: () => void;
};

export function JobFilters({
  control,
  workMode,
  source,
  savedOnly,
  remoteOnly,
  minScore,
  hideSavedToggle = false,
  onWorkModeChange,
  onSourceChange,
  onSavedOnlyChange,
  onRemoteOnlyChange,
  onMinScoreChange,
  onClear,
}: JobFiltersProps) {
  const hasActiveFilters =
    !!workMode ||
    !!source ||
    (!hideSavedToggle && savedOnly) ||
    remoteOnly ||
    minScore !== undefined;

  return (
    <div className="flex flex-col gap-3">
      <div className="flex flex-col gap-2 sm:flex-row">
        <div className="relative flex-1">
          <SearchIcon className="absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" />
          <Controller
            control={control}
            name="company"
            render={({ field }) => (
              <Input placeholder="Filtrar por empresa" className="pl-9" {...field} />
            )}
          />
        </div>
        <div className="relative flex-1">
          <MapPinIcon className="absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" />
          <Controller
            control={control}
            name="location"
            render={({ field }) => (
              <Input
                placeholder="Localização (ex.: Brasil, São Paulo)"
                className="pl-9"
                {...field}
              />
            )}
          />
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <Select
          value={workMode ?? "all"}
          onValueChange={(value) => onWorkModeChange(value as WorkMode | "all")}
        >
          <SelectTrigger size="sm">
            <SelectValue placeholder="Modalidade" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">Todas as modalidades</SelectItem>
            {workModeOptions.map((option) => (
              <SelectItem key={option} value={option}>
                {option}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        <Select
          value={source ?? "all"}
          onValueChange={(value) => onSourceChange(value as JobSource | "all")}
        >
          <SelectTrigger size="sm">
            <SelectValue placeholder="Fonte" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">Todas as fontes</SelectItem>
            {jobSourceOptions.map((option) => (
              <SelectItem key={option} value={option}>
                {option}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        <Input
          type="number"
          min={0}
          max={100}
          placeholder="Match mín. %"
          className="h-8 w-32"
          value={minScore ?? ""}
          onChange={(event) => onMinScoreChange(event.target.value)}
        />

        <Button
          type="button"
          size="sm"
          variant={remoteOnly ? "default" : "outline"}
          onClick={() => onRemoteOnlyChange(!remoteOnly)}
        >
          Remoto p/ LATAM
        </Button>

        {!hideSavedToggle && (
          <Button
            type="button"
            size="sm"
            variant={savedOnly ? "default" : "outline"}
            onClick={() => onSavedOnlyChange(!savedOnly)}
          >
            Só salvas
          </Button>
        )}

        {hasActiveFilters && (
          <Button type="button" size="sm" variant="ghost" onClick={onClear}>
            <XIcon className="size-4" />
            Limpar filtros
          </Button>
        )}
      </div>
    </div>
  );
}
