"use client";

import { useRef } from "react";
import { Loader2Icon, UploadIcon } from "lucide-react";
import { toast } from "sonner";

import { Button } from "@/components/ui/button";

import { useParseResume } from "../../hooks/use-parse-resume";
import type { ProfilePayload } from "../../types";

type ImportResumeButtonProps = {
  onParsed: (payload: ProfilePayload) => void;
};

export function ImportResumeButton({ onParsed }: ImportResumeButtonProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const parseResume = useParseResume();

  const handleFileChange = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;

    try {
      const payload = await parseResume.mutateAsync(file);
      onParsed(payload);
      toast.success("Currículo importado — revise os campos antes de salvar.");
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Erro inesperado");
    }
  };

  return (
    <>
      <input
        ref={inputRef}
        type="file"
        accept="application/pdf"
        className="hidden"
        onChange={handleFileChange}
      />
      <Button
        type="button"
        variant="outline"
        size="sm"
        disabled={parseResume.isPending}
        onClick={() => inputRef.current?.click()}
      >
        {parseResume.isPending ? (
          <Loader2Icon className="size-4 animate-spin" />
        ) : (
          <UploadIcon className="size-4" />
        )}
        Importar currículo (PDF)
      </Button>
    </>
  );
}
