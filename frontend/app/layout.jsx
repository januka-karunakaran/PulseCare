import { ThemeProvider } from "./components/ThemeProvider";
import { LocaleProvider } from "../i18n/LocaleContext";
import ServiceWorkerRegister from "./components/mobile/ServiceWorkerRegister";
import "./globals.css";

export const metadata = {
  title: "PulseCare | Modern Multi-Speciality Clinic & Health System",
  description: "PulseCare — Next-generation multi-speciality clinical care, advanced medical technology, and 24/7 patient-first healthcare.",
  manifest: "/manifest.webmanifest",
  icons: {
    icon: "/icons/icon-192.svg",
    apple: "/icons/icon-192.svg",
  },
};

export const viewport = {
  themeColor: "#0056D2",
  width: "device-width",
  initialScale: 1,
  viewportFit: "cover",
};

export default function RootLayout({ children }) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body suppressHydrationWarning>
        <ThemeProvider>
          <LocaleProvider>
            <ServiceWorkerRegister />
            {children}
          </LocaleProvider>
        </ThemeProvider>
      </body>
    </html>
  );
}
