import Link from 'next/link'
import { Logo } from './nav'

const portales = [
  ['Empresas', '/empresas/login'],
  ['Comedores', '/comedores/login'],
  ['Empleados', '/empleados/login'],
  ['Administración', '/login'],
] as const

export function Pie() {
  return (
    // Espacio extra abajo en celular para que el botón flotante de contacto no tape los enlaces.
    <footer className="border-t border-white/10 pb-20 sm:pb-0">
      <div className="mx-auto grid max-w-7xl gap-10 px-5 py-14 md:grid-cols-[1fr_auto_auto] md:gap-16 lg:px-8">
        <div className="flex flex-col items-start gap-4">
          <Logo />
          <p className="max-w-xs text-sm leading-6 text-lcream/65">Comida de comedores certificados para empresas y personas en Guadalajara.</p>
        </div>
        <nav aria-label="Portales">
          <p className="font-mono-dato text-xs uppercase tracking-[0.14em] text-lcream/55">Iniciar sesión</p>
          <ul className="mt-4 flex flex-col gap-3 text-sm font-medium text-lcream/80">
            {portales.map(([texto, href]) => <li key={href}><Link href={href} className="transition-colors hover:text-lgold">{texto}</Link></li>)}
          </ul>
        </nav>
        <nav aria-label="Más">
          <p className="font-mono-dato text-xs uppercase tracking-[0.14em] text-lcream/55">Más</p>
          <ul className="mt-4 flex flex-col gap-3 text-sm font-medium text-lcream/80">
            <li><a href="#arma-tu-semana" className="transition-colors hover:text-lgold">Arma tu semana</a></li>
            <li><a href="#contacto" className="transition-colors hover:text-lgold">Contacto</a></li>
            <li><Link href="/juego" className="transition-colors hover:text-lgold">Juego</Link></li>
          </ul>
        </nav>
      </div>
      <div className="mx-auto max-w-7xl border-t border-white/10 px-5 py-6 lg:px-8">
        <p className="font-mono-dato text-xs text-lcream/55">© 2026 EasyLunch · Guadalajara, Jalisco</p>
      </div>
    </footer>
  )
}
