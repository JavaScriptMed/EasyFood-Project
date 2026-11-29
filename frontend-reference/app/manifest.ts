import type { MetadataRoute } from 'next'

/** Lo que permite instalar EasyLunch en la pantalla de inicio del celular (se publica en /manifest.webmanifest). */
export default function manifest(): MetadataRoute.Manifest {
  return {
    id: '/',
    name: 'EasyLunch · Tu comida de la semana',
    short_name: 'EasyLunch',
    description: 'Comedores certificados cocinan y EasyLunch lleva la comida a tu empresa o a tu casa en Guadalajara.',
    lang: 'es-MX',
    start_url: '/',
    scope: '/',
    display: 'standalone',
    background_color: '#0e161d',
    theme_color: '#0e161d',
    icons: [
      { src: '/iconos/icono-192.png', sizes: '192x192', type: 'image/png', purpose: 'any' },
      { src: '/iconos/icono-512.png', sizes: '512x512', type: 'image/png', purpose: 'any' },
      // Android recorta este en círculo u otra forma: el logo va dentro de la zona segura.
      { src: '/iconos/adaptable-512.png', sizes: '512x512', type: 'image/png', purpose: 'maskable' },
    ],
    // Accesos que aparecen al dejar presionado el ícono (Android).
    shortcuts: [
      { name: 'Empleados', url: '/empleados/login' },
      { name: 'Empresas', url: '/empresas/login' },
      { name: 'Comedores', url: '/comedores/login' },
      { name: 'Administración', url: '/login' },
    ],
  }
}
