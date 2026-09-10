import { AppSidebar } from "@/components/app-sidebar";
import { SidebarProvider, SidebarTrigger } from "@/components/ui/sidebar";

type DashboardProps = {
  children: React.ReactNode;
};

export default function DashboardLayout({ children }: DashboardProps) {
  return (
    <SidebarProvider className="h-full">
      <AppSidebar />

      <main className="flex min-h-0 w-full flex-1 flex-col overflow-y-auto bg-muted/40">
        <SidebarTrigger className="m-2" />
        {children}
      </main>
    </SidebarProvider>
  );
}
