import { Suspense } from "react";

import { Skeleton } from "@/components/ui/skeleton";
import { JobSearch } from "@/features/Job/components/JobSearch";

const SearchPage = () => {
  return (
    <Suspense
      fallback={
        <div className="flex flex-col gap-4 p-6">
          <Skeleton className="h-8 w-64" />
          <Skeleton className="h-64 w-full" />
        </div>
      }
    >
      <JobSearch />
    </Suspense>
  );
};

export default SearchPage;
