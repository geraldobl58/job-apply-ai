"use client";

import { Badge } from "@/components/ui/badge";
import {
  Drawer,
  DrawerContent,
  DrawerDescription,
  DrawerHeader,
  DrawerTitle,
} from "@/components/ui/drawer";
import { Separator } from "@/components/ui/separator";
import { useJob } from "@/features/Job/hooks/use-job";

import { MOCK_INTERVIEW_STATUS_LABEL, type MockInterviewSession } from "../../types";
import { AnswerForm } from "./AnswerForm";

type SessionDetailDrawerProps = {
  session?: MockInterviewSession;
  open: boolean;
  onOpenChange: (open: boolean) => void;
};

export function SessionDetailDrawer({
  session,
  open,
  onOpenChange,
}: SessionDetailDrawerProps) {
  const { job } = useJob(session?.jobId ?? "");

  if (!session) {
    return null;
  }

  return (
    <Drawer open={open} onOpenChange={onOpenChange} direction="right">
      <DrawerContent className="data-[vaul-drawer-direction=right]:sm:max-w-2xl">
        <DrawerHeader>
          <DrawerTitle className="text-base">
            {job?.title ?? "Entrevista"}
          </DrawerTitle>
          <DrawerDescription>{job?.company}</DrawerDescription>
          <Badge
            variant={session.status === "COMPLETED" ? "secondary" : "outline"}
            className="w-fit"
          >
            {MOCK_INTERVIEW_STATUS_LABEL[session.status]}
          </Badge>
        </DrawerHeader>

        <div className="flex flex-col gap-5 overflow-y-auto px-4 pb-6">
          {session.status === "IN_PROGRESS" ? (
            <AnswerForm key={session.id} session={session} />
          ) : (
            session.questions.map((item, index) => (
              <div key={index} className="flex flex-col gap-2">
                <div className="text-sm font-semibold">
                  {index + 1}. {item.question}
                </div>
                <p className="text-sm text-muted-foreground">{item.answer}</p>
                {item.feedback && (
                  <>
                    <Separator />
                    <p className="text-sm leading-relaxed">{item.feedback}</p>
                  </>
                )}
              </div>
            ))
          )}
        </div>
      </DrawerContent>
    </Drawer>
  );
}
