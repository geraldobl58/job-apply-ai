import { api } from "@/config/api";

import type { BatchApprovalResult } from "../types";

export async function postApproveBatch(
  jobIds: string[],
): Promise<BatchApprovalResult> {
  return api
    .post("api/v1/application/approve-batch", { json: { jobIds } })
    .json<BatchApprovalResult>();
}
