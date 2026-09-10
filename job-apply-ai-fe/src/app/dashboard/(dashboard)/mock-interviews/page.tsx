import { HeadphonesIcon } from "lucide-react";

import { Card, CardContent } from "@/components/ui/card";

const MockInterviewsPage = () => {
  return (
    <div className="flex flex-col gap-4 p-6">
      <div>
        <h1 className="text-2xl font-extrabold tracking-tight">Mock Interviews</h1>
        <p className="text-sm text-muted-foreground">
          Prática de entrevista com IA a partir de uma vaga real.
        </p>
      </div>

      <Card className="max-w-lg">
        <CardContent className="flex flex-col items-center gap-3 py-12 text-center">
          <div className="flex size-14 items-center justify-center rounded-2xl bg-muted">
            <HeadphonesIcon className="size-6 text-muted-foreground" strokeWidth={1.5} />
          </div>
          <div className="font-semibold">Ainda não implementado</div>
          <p className="text-sm text-muted-foreground">
            Essa é a Fase 10 do roadmap — um cliente separado pra um serviço de
            IA de entrevista, vinculado a uma vaga real. O backend ainda não
            tem nenhum endpoint pra isso.
          </p>
        </CardContent>
      </Card>
    </div>
  );
};

export default MockInterviewsPage;
