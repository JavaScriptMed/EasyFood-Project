'use client'

import { Menu } from '@base-ui/react/menu'
import Link from 'next/link'
import { Building2, ChefHat, ChevronDown, ShieldCheck, UserRound } from 'lucide-react'

/** Cada quien entra por su portal: aquí están los cuatro, a un clic desde la barra. */
const portales = [
  { nombre: 'Empresas', detalle: 'Recursos humanos: tu equipo y tu consumo', href: '/empresas/login', Icono: Building2 },
  { nombre: 'Comedores', detalle: 'Tus platillos, producción y pagos', href: '/comedores/login', Icono: ChefHat },
  { nombre: 'Empleados', detalle: 'Elige tu comida', href: '/empleados/login', Icono: UserRound },
  { nombre: 'Administración', detalle: 'Equipo de EasyLunch', href: '/login', Icono: ShieldCheck },
]

export function Acceso() {
  return (
    <Menu.Root modal={false}>
      <Menu.Trigger className="group inline-flex items-center gap-1.5 whitespace-nowrap rounded-full border border-lgold/70 px-3 py-1.5 text-sm font-semibold text-lcream outline-none transition-colors hover:bg-lgold/15 hover:text-lgold focus-visible:ring-2 focus-visible:ring-lgold data-[popup-open]:bg-lgold data-[popup-open]:text-lbg sm:px-4 sm:py-2">
        {/* En celular angosto no cabe el texto completo junto al logo y «Juego». */}
        <span className="min-[440px]:hidden">Entrar</span>
        <span className="hidden min-[440px]:inline">Iniciar sesión</span>
        <ChevronDown className="hidden size-4 shrink-0 transition-transform min-[440px]:block group-data-[popup-open]:rotate-180" aria-hidden="true" />
      </Menu.Trigger>
      <Menu.Portal>
        <Menu.Positioner sideOffset={10} align="end" collisionPadding={12} className="z-[60] outline-none">
          <Menu.Popup className="w-[min(20rem,calc(100vw-1.5rem))] rounded-2xl border border-lgold/40 bg-lbg p-2 text-lcream shadow-[0_24px_60px_-20px_rgba(0,0,0,0.9)] outline-none">
            <p className="px-3 pb-1 pt-2 text-xs font-bold uppercase tracking-[0.18em] text-lgold">¿Quién eres?</p>
            {portales.map(({ nombre, detalle, href, Icono }) => (
              <Menu.Item key={href} render={<Link href={href} />} className="flex cursor-pointer items-center gap-3 rounded-xl px-3 py-2.5 outline-none data-[highlighted]:bg-lgold/15">
                <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-lgold/15 text-lgold"><Icono className="size-5" aria-hidden="true" /></span>
                <span className="min-w-0">
                  <span className="block text-sm font-semibold">{nombre}</span>
                  <span className="block text-xs leading-5 text-lcream/65">{detalle}</span>
                </span>
              </Menu.Item>
            ))}
          </Menu.Popup>
        </Menu.Positioner>
      </Menu.Portal>
    </Menu.Root>
  )
}
