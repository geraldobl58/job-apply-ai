import { DocumentsList } from "@/features/Application/components/DocumentsList";

const ResumesPage = () => {
  return (
    <DocumentsList
      title="Currículos"
      description="Currículos gerados por IA a partir do seu perfil, um por vaga."
      docType="resume"
      emptyHint="Nenhum currículo gerado ainda. Gere um a partir de uma candidatura no Job Hub."
    />
  );
};

export default ResumesPage;
