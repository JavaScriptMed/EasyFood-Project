'use client'

import { Menu } from '@base-ui/react/menu'
import { Mail, MessageCircle, MessagesSquare, Phone, PenLine, X } from 'lucide-react'
import type { ReactNode } from 'react'
import { CONTACTO } from '@/lib/contacto'

// Lucide no trae logotipos de marcas: estos tres se dibujan aquí.
const trazo = { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2, strokeLinecap: 'round', strokeLinejoin: 'round', className: 'size-5', 'aria-hidden': true } as const
const Instagram = () => <svg {...trazo}><rect x="3" y="3" width="18" height="18" rx="5" /><circle cx="12" cy="12" r="4" /><path d="M17.5 6.5h.01" /></svg>
const Facebook = () => <svg {...trazo}><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z" /></svg>
const TikTok = () => <svg {...trazo}><path d="M14 3v11.5a4.5 4.5 0 1 1-4.5-4.5M14 3c.5 3 2.5 5 5.5 5.5" /></svg>

type Red = { nombre: string; href: string; icono: ReactNode }

/** Las redes que ya tienen dato; el formulario de la página siempre está. */
function redes(): Red[] {
  const lista: (Red | false)[] = [
    !!CONTACTO.whatsapp && { nombre: 'WhatsApp', href: `https://wa.me/${CONTACTO.whatsapp.replace(/\D/g, '')}`, icono: <MessageCircle className="size-5" aria-hidden="true" /> },
    !!CONTACTO.instagram && { nombre: 'Instagram', href: CONTACTO.instagram, icono: <Instagram /> },
    !!CONTACTO.facebook && { nombre: 'Facebook', href: CONTACTO.facebook, icono: <Facebook /> },
    !!CONTACTO.tiktok && { nombre: 'TikTok', href: CONTACTO.tiktok, icono: <TikTok /> },
    !!CONTACTO.telefono && { nombre: 'Llamar', href: `tel:${CONTACTO.telefono.replace(/[^\d+]/g, '')}`, icono: <Phone className="size-5" aria-hidden="true" /> },
    !!CONTACTO.correo && { nombre: 'Correo', href: `mailto:${CONTACTO.correo}`, icono: <Mail className="size-5" aria-hidden="true" /> },
    { nombre: 'Escríbenos', href: '#contacto', icono: <PenLine className="size-5" aria-hidden="true" /> },
  ]
  return lista.filter((r): r is Red => !!r)
}

/** Botón fijo abajo a la derecha: al presionarlo salen las formas de contactarnos. */
export function RedesFlotante() {
  return (
    <Menu.Root modal={false}>
      <Menu.Trigger aria-label="Contáctanos" className="group fixed bottom-5 right-5 z-40 grid size-14 place-items-center rounded-full bg-lgold text-lbg shadow-[0_14px_40px_-8px_rgba(224,168,19,0.85)] outline-none transition-transform hover:scale-105 focus-visible:ring-2 focus-visible:ring-lcream">
        <MessagesSquare className="size-6 group-data-[popup-open]:hidden" aria-hidden="true" />
        <X className="hidden size-6 group-data-[popup-open]:block" aria-hidden="true" />
      </Menu.Trigger>
      <Menu.Portal>
        <Menu.Positioner side="top" align="end" sideOffset={12} collisionPadding={12} className="z-[60] outline-none">
          <Menu.Popup className="w-60 rounded-2xl border border-lgold/40 bg-lbg p-2 text-lcream shadow-[0_24px_60px_-20px_rgba(0,0,0,0.9)] outline-none">
            <p className="px-3 pb-1 pt-2 text-xs font-bold uppercase tracking-[0.18em] text-lgold">Contáctanos</p>
            {redes().map(({ nombre, href, icono }) => (
              <Menu.Item key={nombre} render={<a href={href} {...(href.startsWith('http') ? { target: '_blank', rel: 'noopener noreferrer' } : {})} />} className="flex cursor-pointer items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-semibold outline-none data-[highlighted]:bg-lgold/15">
                <span className="grid size-9 shrink-0 place-items-center rounded-xl bg-lgold/15 text-lgold">{icono}</span>
                {nombre}
              </Menu.Item>
            ))}
          </Menu.Popup>
        </Menu.Positioner>
      </Menu.Portal>
    </Menu.Root>
  )
}
