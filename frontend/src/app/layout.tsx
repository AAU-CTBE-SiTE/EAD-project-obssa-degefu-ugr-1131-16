import type { Metadata } from "next";
import { Fraunces, Outfit } from "next/font/google";
import { AppShell } from "@/components/AppShell";
import { AuthHydrator } from "@/components/AuthHydrator";
import "./globals.css";

const outfit = Outfit({
  subsets: ["latin"],
  variable: "--font-sans",
});

const fraunces = Fraunces({
  subsets: ["latin"],
  variable: "--font-serif",
});

export const metadata: Metadata = {
  title: "Ferfer Tera Restaurant",
  description: "Order firfir, pickup, and delivery from Ferfer Tera branches in Addis Ababa.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className={`${outfit.variable} ${fraunces.variable} antialiased`}>
        <AuthHydrator>
          <AppShell>{children}</AppShell>
        </AuthHydrator>
      </body>
    </html>
  );
}
