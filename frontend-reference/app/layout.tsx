import { Analytics } from '@vercel/analytics/next'
import type { Metadata, Viewport } from 'next'
import { DM_Sans, IBM_Plex_Mono, Inter, Newsreader, Plus_Jakarta_Sans } from 'next/font/google'
import { DemoCuentas } from '@/components/demo-cuentas'
import { AvisosTema } from '@/components/tema'
import { scriptTema } from '@/lib/tema'
import './globals.css'

const inter = Inter({ subsets: ['latin'], variable: '--font-inter' })
const jakarta = Plus_Jakarta_Sans({ subsets: ['latin'], variable: '--font-jakarta' })
const dmSans = DM_Sans({ subsets: ['latin'], variable: '--font-dm-sans' })
// Titulares editoriales de la portada y los accesos; la monoespaciada solo para datos (horas, días, kcal).
const newsreader = Newsreader({ subsets: ['latin'], variable: '--font-newsreader', style: ['normal', 'italic'], axes: ['opsz'] })
const plexMono = IBM_Plex_Mono({ subsets: ['latin'], weight: ['400', '500', '600'], variable: '--font-plex-mono' })

export const metadata: Metadata = {
  title: 'EasyLunch · Tu comida de la semana, resuelta',
  description: 'Comedores certificados cocinan y EasyLunch lleva la comida a tu empresa o a tu casa en Guadalajara.',
  applicationName: 'EasyLunch',
  // En iPhone: nombre bajo el ícono y apertura como app al agregarla a la pantalla de inicio.
  appleWebApp: { capable: true, title: 'EasyLunch', statusBarStyle: 'default' },
  icons: {
    icon: [
      { url: '/iconos/favicon-48.png', sizes: '48x48', type: 'image/png' },
      { url: '/iconos/icono-192.png', sizes: '192x192', type: 'image/png' },
    ],
    apple: '/iconos/apple-180.png',
  },
}

export const viewport: Viewport = {
  colorScheme: 'light dark',
  themeColor: [
    { media: '(prefers-color-scheme: light)', color: '#faf8f2' },
    { media: '(prefers-color-scheme: dark)', color: '#0e161d' },
  ],
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="es-MX" suppressHydrationWarning>
      <head>
        <script dangerouslySetInnerHTML={{ __html: scriptTema }} />
      </head>
      <body className={`${inter.variable} ${jakarta.variable} ${dmSans.variable} ${newsreader.variable} ${plexMono.variable} antialiased`}>
        {children}
        <DemoCuentas />
        <AvisosTema />
        {process.env.NODE_ENV === 'production' && <Analytics />}
      </body>
    </html>
  )
}
