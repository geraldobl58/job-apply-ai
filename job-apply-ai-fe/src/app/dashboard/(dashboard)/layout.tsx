import { AppSidebar } from "@/components/app-sidebar";
import { SidebarProvider, SidebarTrigger } from "@/components/ui/sidebar";

type DashboardProps = {
  children: React.ReactNode;
};

export default function DashboardLayout({ children }: DashboardProps) {
  return (
    <SidebarProvider>
      <AppSidebar />

      <main className="flex flex-col w-full h-screen overflow-y-auto bg-muted/40">
        <SidebarTrigger className="m-2" />
        {children}
      </main>
    </SidebarProvider>
  );
}
