'use client'

import { Popover } from '@base-ui/react/popover'
import { Clock3, Mail, MapPin, MessageCircle, MessagesSquare, PenLine, Phone, X } from 'lucide-react'
import { useEffect, useState, type ReactNode } from 'react'
import { CONTACTO } from '@/lib/contacto'

// Lucide no trae logotipos de marcas: estos tres se dibujan aquí.
const trazo = { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2, strokeLinecap: 'round', strokeLinejoin: 'round', className: 'size-5', 'aria-hidden': true } as const
const Instagram = () => <svg {...trazo}><rect x="3" y="3" width="18" height="18" rx="5" /><circle cx="12" cy="12" r="4" /><path d="M17.5 6.5h.01" /></svg>
const Facebook = () => <svg {...trazo}><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z" /></svg>
const TikTok = () => <svg {...trazo}><path d="M14 3v11.5a4.5 4.5 0 1 1-4.5-4.5M14 3c.5 3 2.5 5 5.5 5.5" /></svg>

const externo = (href: string) => (href.startsWith('http') ? { target: '_blank', rel: 'noopener noreferrer' } : {})

/** Un dato de contacto: es un enlace si sirve para algo (escribir, llamar); si no, solo se lee. */
function Dato({ icono, etiqueta, valor, href }: { icono: ReactNode; etiqueta: string; valor: string; href?: string }) {
  const contenido = (
    <>
      <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-lgold/15 text-lgold">{icono}</span>
      <span className="min-w-0">
        <span className="block text-xs text-lcream/60">{etiqueta}</span>
        <span className="block break-words text-sm text-lcream">{valor}</span>
      </span>
    </>
  )
  const clase = 'flex items-center gap-3 rounded-xl px-2 py-2'
  return <li>{href ? <a href={href} {...externo(href)} className={`${clase} outline-none transition-colors hover:bg-lgold/15 focus-visible:bg-lgold/15`}>{contenido}</a> : <div className={clase}>{contenido}</div>}</li>
}

/** Botón fijo abajo a la derecha: al presionarlo muestra toda la información de contacto. */
export function RedesFlotante() {
  const [abierto, setAbierto] = useState(false)
  // Junto al formulario sobra: se oculta mientras la sección de contacto está en pantalla.
  const [enContacto, setEnContacto] = useState(false)
  useEffect(() => {
    const el = document.getElementById('contacto')
    if (!el) return
    const vista = new IntersectionObserver(([e]) => setEnContacto(e.isIntersecting), { threshold: 0.15 })
    vista.observe(el)
    return () => vista.disconnect()
  }, [])
  const { whatsapp, telefono, correo, ubicacion, horario } = CONTACTO
  const redes = [
    { nombre: 'Instagram', href: CONTACTO.instagram, icono: <Instagram /> },
    { nombre: 'Facebook', href: CONTACTO.facebook, icono: <Facebook /> },
    { nombre: 'TikTok', href: CONTACTO.tiktok, icono: <TikTok /> },
  ].filter((r) => r.href)
  const icono = 'size-5'

  return (
    <Popover.Root open={abierto} onOpenChange={setAbierto}>
      <Popover.Trigger aria-label="Contáctanos" tabIndex={enContacto && !abierto ? -1 : undefined} className={`group fixed bottom-5 right-5 z-40 grid size-14 place-items-center rounded-full bg-lgold text-lbg shadow-[0_14px_40px_-12px_rgba(0,0,0,0.8)] outline-none transition-[translate,opacity,scale] duration-200 active:scale-[0.97] focus-visible:ring-2 focus-visible:ring-lcream ${enContacto && !abierto ? 'pointer-events-none translate-y-3 opacity-0' : ''}`}>
        <MessagesSquare className="size-6 group-data-[popup-open]:hidden" aria-hidden="true" />
        <X className="hidden size-6 group-data-[popup-open]:block" aria-hidden="true" />
      </Popover.Trigger>
      <Popover.Portal>
        <Popover.Positioner side="top" align="end" sideOffset={12} collisionPadding={12} className="z-[60]">
          <Popover.Popup className="emergente max-h-[var(--available-height)] w-[min(20rem,calc(100vw-1.5rem))] overflow-y-auto rounded-2xl border border-lgold/40 bg-lbg p-3 text-lcream shadow-[0_24px_60px_-20px_rgba(0,0,0,0.9)] outline-none">
            <Popover.Title className="px-2 pb-1 pt-1 font-serif-display text-2xl text-lcream">Contáctanos</Popover.Title>
            <ul>
              {whatsapp && <Dato icono={<MessageCircle className={icono} aria-hidden="true" />} etiqueta="WhatsApp" valor={whatsapp} href={`https://wa.me/${whatsapp.replace(/\D/g, '')}`} />}
              {telefono && <Dato icono={<Phone className={icono} aria-hidden="true" />} etiqueta="Teléfono" valor={telefono} href={`tel:${telefono.replace(/[^\d+]/g, '')}`} />}
              {correo && <Dato icono={<Mail className={icono} aria-hidden="true" />} etiqueta="Correo" valor={correo} href={`mailto:${correo}`} />}
              {ubicacion && <Dato icono={<MapPin className={icono} aria-hidden="true" />} etiqueta="Ubicación" valor={ubicacion} />}
              {horario && <Dato icono={<Clock3 className={icono} aria-hidden="true" />} etiqueta="Horario" valor={horario} />}
            </ul>
            {redes.length > 0 && (
              <ul aria-label="Redes sociales" className="mt-2 flex gap-2 px-2">
                {redes.map((r) => <li key={r.nombre}><a href={r.href} {...externo(r.href)} aria-label={r.nombre} title={r.nombre} className="grid size-11 place-items-center rounded-xl border border-lgold/45 text-lgold transition-colors hover:bg-lgold hover:text-lbg">{r.icono}</a></li>)}
              </ul>
            )}
            <a href="#contacto" onClick={() => setAbierto(false)} className="presionable mt-3 flex items-center justify-center gap-2 rounded-full bg-lgold px-4 py-3 text-sm font-semibold text-lbg hover:bg-lgold-claro"><PenLine className="size-4" aria-hidden="true" /> Escríbenos</a>
          </Popover.Popup>
        </Popover.Positioner>
      </Popover.Portal>
    </Popover.Root>
  )
}
