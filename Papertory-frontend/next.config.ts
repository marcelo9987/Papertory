import type { NextConfig } from "next";

// URL del backend Spring Boot. Las peticiones a /api/* se reenvían allí desde el servidor de Next,
// así el navegador solo habla con el front y no hace falta configurar CORS en el backend.
const urlBackend = process.env.PAPERTORY_API_URL ?? "http://localhost:8080";

// Gatos de http.cat en los mensajes de error: activados salvo que se ponga PAPERTORY_GATOS_HTTP=false
const gatosHttp = process.env.PAPERTORY_GATOS_HTTP === "false" ? "false" : "true";

const nextConfig: NextConfig = {
  reactCompiler: true,
  // El indicador de desarrollo de Next tapaba el botón "Cerrar sesión" del menú
  devIndicators: { position: "bottom-right" },
  // No generar AGENTS.md al arrancar next dev
  agentRules: false,
  experimental: { agentUpgrade: false },
  // Permite abrir el servidor de desarrollo desde otros equipos de la red local
  allowedDevOrigins: ["192.168.2.116"],
  // Valores de configuración que necesita el navegador (se fijan al arrancar next dev o al compilar)
  env: { PAPERTORY_GATOS_HTTP: gatosHttp },
  async rewrites() {
    return [
      // Comprobación de salud sin sesión: el login la usa para despertar el backend (ver despertarServidor)
      {
        source: "/api/salud",
        destination: `${urlBackend}/actuator/health`,
      },
      {
        source: "/api/:ruta*",
        destination: `${urlBackend}/api/:ruta*`,
      },
    ];
  },
};

export default nextConfig;
