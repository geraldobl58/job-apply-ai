"use client";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { Preferences } from "@/features/Preferences/components/Preferences";

import { useProfiles } from "../../hooks/use-profiles";
import { ProfileForm } from "../ProfileForm";

export function Profile() {
  const { profile, isLoading, error, refetch } = useProfiles();

  if (isLoading) {
    return (
      <div className="flex flex-col gap-4 p-6">
        <Skeleton className="h-8 w-64" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (error) {
    return (
      <Card className="m-6">
        <CardHeader>
          <CardTitle>Não foi possível carregar o perfil</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col gap-4">
          <p className="text-sm text-muted-foreground">{error.message}</p>
          <Button className="w-fit" onClick={() => refetch()}>
            Tentar novamente
          </Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <div className="flex flex-col gap-4 p-6">
      <div>
        <h1 className="text-2xl font-extrabold tracking-tight">Perfil</h1>
        <p className="text-sm text-muted-foreground">
          {profile
            ? "Currículo mestre usado no matching e na geração de conteúdo."
            : "Cadastre seu currículo mestre pra começar a coletar e pontuar vagas."}
        </p>
      </div>
      <ProfileForm profile={profile} />
      <Preferences />
    </div>
  );
}
