import { Suspense } from "react";

import { Skeleton } from "@/components/ui/skeleton";
import { JobSearch } from "@/features/Job/components/JobSearch";

const SavedJobsPage = () => {
  return (
    <Suspense
      fallback={
        <div className="flex flex-col gap-4 p-6">
          <Skeleton className="h-8 w-64" />
          <Skeleton className="h-64 w-full" />
        </div>
      }
    >
      <JobSearch
        title="Vagas salvas"
        description="Vagas que você bookmarcou pra revisar depois."
        forcedSaved
      />
    </Suspense>
  );
};

export default SavedJobsPage;
