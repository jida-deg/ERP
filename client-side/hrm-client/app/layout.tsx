import type { Metadata } from "next";
// import "./globals.css";



export const metadata: Metadata = {
  title: "ERP for HRM",
  description: "Human Resource Management System",
};

export default function RootLayout(
  {children

  }: Readonly <{ children: React.ReactNode }>) {
    return (
      <html lang="en">
        <body >
          <main>
            {children}
          </main>
        </body>
      </html>
    );
  }
 
