import type { Metadata } from "next";

import { Inter, Space_Grotesk } from "next/font/google";

import { QueryProvider } from "@/providers/query-provider";
import { Toaster } from "@/components/ui/sonner";

import { cn } from "@/lib/utils";

import "./globals.css";

const spaceGrotesk = Space_Grotesk({
  subsets: ["latin"],
  variable: "--font-heading",
});

const inter = Inter({ subsets: ["latin"], variable: "--font-sans" });

export const metadata: Metadata = {
  title: "Job Apply AI",
  description:
    "Job Apply AI is a platform that helps you to apply for jobs using AI.",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      suppressHydrationWarning
      className={cn("h-full", "antialiased", "font-sans", inter.variable, spaceGrotesk.variable)}
    >
      <body className="h-full flex flex-col overflow-hidden">
        <QueryProvider>{children}</QueryProvider>
        <Toaster />
      </body>
    </html>
  );
}
