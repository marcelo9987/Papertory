import type { Metadata } from "next";
import { Geist } from "next/font/google";
import React from "react";
import "./globals.css";
import { AuthProvider } from "@/context/AuthContext";
import { IdiomaProvider } from "@/context/IdiomaContext";
import { AvisoServidor } from "@/components/AvisoServidor/AvisoServidor";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

// Sin "title": cada pantalla pone el suyo con document.title en el idioma elegido.
// Si aquí hubiera uno, Next lo vuelve a insertar en <head> después y tapa el de la pantalla.
export const metadata: Metadata = {
  description: "Gestión de inventario de material promocional y merchandising",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="es" className={geistSans.variable}>
      <body>
        <IdiomaProvider>
          <AuthProvider>
            {children}
          </AuthProvider>
          <AvisoServidor/>
        </IdiomaProvider>
      </body>
    </html>
  );
}
