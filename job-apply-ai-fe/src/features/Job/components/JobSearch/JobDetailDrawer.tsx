"use client";

import { BookmarkIcon, ExternalLinkIcon } from "lucide-react";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Drawer,
  DrawerContent,
  DrawerDescription,
  DrawerFooter,
  DrawerHeader,
  DrawerTitle,
} from "@/components/ui/drawer";

import type { Job } from "../../types";

type JobDetailDrawerProps = {
  job?: Job;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onToggleSaved: (id: string) => void;
  isTogglingSaved: boolean;
};

export function JobDetailDrawer({
  job,
  open,
  onOpenChange,
  onToggleSaved,
  isTogglingSaved,
}: JobDetailDrawerProps) {
  if (!job) {
    return null;
  }

  return (
    <Drawer open={open} onOpenChange={onOpenChange} direction="right">
      <DrawerContent className="data-[vaul-drawer-direction=right]:sm:max-w-3xl">
        <DrawerHeader>
          <DrawerTitle className="text-base">{job.title}</DrawerTitle>
          <DrawerDescription>
            {job.company}
            {job.location ? ` · ${job.location}` : ""}
          </DrawerDescription>
        </DrawerHeader>

        <div className="flex flex-col gap-4 overflow-y-auto px-4">
          <div className="flex flex-wrap gap-1.5">
            <Badge variant="outline">{job.source}</Badge>
            {job.workMode && <Badge variant="outline">{job.workMode}</Badge>}
            {job.matchScore !== null && (
              <Badge variant="secondary">{Math.round(job.matchScore)}% match</Badge>
            )}
            {job.remoteEligibleLatam && (
              <Badge variant="outline">Remoto p/ LATAM</Badge>
            )}
          </div>

          <p className="text-sm leading-relaxed whitespace-pre-line text-foreground">
            {job.description}
          </p>
        </div>

        <DrawerFooter className="flex-row gap-2.5">
          <Button
            type="button"
            variant={job.saved ? "default" : "outline"}
            className="flex-1"
            disabled={isTogglingSaved}
            onClick={() => onToggleSaved(job.id)}
          >
            <BookmarkIcon className="size-4" />
            {job.saved ? "Salva" : "Salvar"}
          </Button>
          <Button type="button" variant="outline" className="flex-1" asChild>
            <a href={job.url} target="_blank" rel="noreferrer">
              <ExternalLinkIcon className="size-4" />
              Abrir vaga
            </a>
          </Button>
        </DrawerFooter>
      </DrawerContent>
    </Drawer>
  );
}
