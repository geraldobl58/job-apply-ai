import { DocumentsList } from "@/features/Application/components/DocumentsList";

const CoverLettersPage = () => {
  return (
    <DocumentsList
      title="Cover Letters"
      description="Cartas de apresentação geradas por IA, uma por vaga."
      docType="coverLetter"
      emptyHint="Nenhuma carta gerada ainda. Gere uma a partir de uma candidatura no Job Hub."
    />
  );
};

export default CoverLettersPage;
