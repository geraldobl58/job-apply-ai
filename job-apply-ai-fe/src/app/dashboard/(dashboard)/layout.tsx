import { AppSidebar } from "@/components/app-sidebar";
import { SidebarProvider, SidebarTrigger } from "@/components/ui/sidebar";

type DashboardProps = {
  children: React.ReactNode;
};

export default function DashboardLayout({ children }: DashboardProps) {
  return (
    <SidebarProvider>
      <AppSidebar />

      <main className="flex flex-col w-full h-screen bg-gray-100">
        <SidebarTrigger />
        {children}
      </main>
    </SidebarProvider>
  );
}
