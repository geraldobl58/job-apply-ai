export type MockInterviewSessionStatus = "IN_PROGRESS" | "COMPLETED";

export const MOCK_INTERVIEW_STATUS_LABEL: Record<MockInterviewSessionStatus, string> = {
  IN_PROGRESS: "Em andamento",
  COMPLETED: "Concluída",
};

export type MockInterviewQuestion = {
  question: string;
  answer: string | null;
  feedback: string | null;
};

export type MockInterviewSession = {
  id: string;
  jobId: string;
  status: MockInterviewSessionStatus;
  questions: MockInterviewQuestion[];
  createdAt: string;
  updatedAt: string;
};

export type ActionResult<T> =
  | { success: true; message: string; data: T }
  | { success: false; message: string };
