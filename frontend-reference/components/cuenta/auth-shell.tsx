'use client'

import type { ComponentProps, ReactNode } from 'react'
import { useState } from 'react'
import { Check, CircleAlert, Eye, EyeOff, Info, LockKeyhole, ShieldCheck } from 'lucide-react'
import { evaluarContrasena } from '@/lib/contrasena'
import type { Portal } from '@/lib/types'
import { VolverAlInicio } from '@/components/volver-al-inicio'
import { Logo } from '@/components/landing/nav'

/** Lo que acompaña a cada portal en el panel de la marca: un titular con su acento y una comanda con las reglas que importan ahí. */
const marca = {
  admin: { titulo: 'La operación del día,', acento: 'en una sola vista.', texto: 'Pedidos, comedores, rutas y entregas de toda la ciudad.', comanda: [['Corte', '18:00'], ['Servicio', 'Lun – Sáb'], ['Ciudad', 'Guadalajara']], aviso: 'Acceso solo para el equipo de EasyLunch.' },
  comedores: { titulo: 'Tu cocina,', acento: 'conectada a más clientes.', texto: 'Publica tus platillos, organiza la producción y recibe los pedidos del día siguiente sin perseguir mensajes.', comanda: [['Pedidos', 'cierran 18:00'], ['Producción', 'solo lo pedido'], ['Contrato', '6 meses']], aviso: '¿Aún no tienes cuenta? Las cuentas de comedor se crean por invitación.' },
  empleados: { titulo: 'Elige tu comida', acento: 'en un minuto.', texto: 'Mira el menú de mañana, escoge tu platillo antes del corte y revisa cuánto cubre tu empresa.', comanda: [['Elige', 'antes de 18:00'], ['Recibe', 'en tu empresa'], ['Servicio', 'Lun – Sáb']], aviso: '¿Aún no tienes cuenta? Tu empresa te envía la invitación.' },
  empresas: { titulo: 'La comida de tu equipo,', acento: 'resuelta.', texto: 'Consulta los pedidos de mañana, administra a tus empleados y revisa tu consumo y facturas.', comanda: [['Subsidio', '0 a 100 %'], ['Factura', 'una al mes'], ['Servicio', 'Lun – Sáb']], aviso: '¿Aún no tienes cuenta? Las cuentas de empresa se crean por invitación.' },
} satisfies Record<Portal, { titulo: string; acento: string; texto: string; comanda: string[][]; aviso: string }>

/** Marca de EasyLunch con la sección actual como migaja (en lugar de un antetítulo sobre el formulario). */
function MarcaConMigaja({ migaja }: { migaja: string }) {
  return (
    <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
      <Logo />
      <span aria-hidden="true" className="text-lcream/30">/</span>
      <span className="text-sm text-lcream/70">{migaja}</span>
    </div>
  )
}

/** La comanda del portal: tres reglas que importan ahí, en formato de ticket de cocina. */
function Comanda({ filas, className = '' }: { filas: string[][]; className?: string }) {
  return (
    <dl className={`comanda grid max-w-sm grid-cols-[auto_1fr] gap-x-6 gap-y-2 px-6 py-7 text-sm ${className}`}>
      {filas.map(([clave, valor]) => (
        <div key={clave} className="contents">
          <dt className="font-mono-dato text-xs uppercase tracking-[0.12em] text-lbg/60">{clave}</dt>
          <dd className="font-mono-dato text-right text-lbg">{valor}</dd>
        </div>
      ))}
    </dl>
  )
}

/** Pantalla dividida de las cuentas: la marca a la izquierda (en pantallas anchas) y el formulario a la derecha. */
export function AuthShell({ portal, eyebrow, titulo, descripcion, volverAlInicio, children }: { portal: Portal; eyebrow: string; titulo: string; descripcion?: string; volverAlInicio?: boolean; children: ReactNode }) {
  const texto = marca[portal]
  return (
    <main className="font-body min-h-screen bg-lbg text-lcream antialiased selection:bg-lgold selection:text-lbg lg:grid lg:grid-cols-[1.05fr_.95fr]">
      <section aria-label="EasyLunch" className="relative isolate hidden overflow-hidden border-r border-white/10 bg-lsurface p-10 lg:flex lg:min-h-screen lg:flex-col lg:justify-between xl:p-14">
        <div aria-hidden="true" className="landing-patron pointer-events-none absolute inset-0 -z-10 !opacity-[0.08]" />
        <MarcaConMigaja migaja={eyebrow} />
        <div className="max-w-xl">
          <p className="font-serif-display text-5xl leading-[1.02] text-lcream xl:text-6xl">{texto.titulo} <em className="italic text-lgold">{texto.acento}</em></p>
          <p className="mt-6 max-w-md text-lg leading-8 text-lcream/75">{texto.texto}</p>
          <Comanda filas={texto.comanda} className="mt-10" />
        </div>
        <p className="font-mono-dato text-xs text-lcream/55">© 2026 EasyLunch · Guadalajara</p>
      </section>

      <section className="flex min-h-screen items-center justify-center px-6 py-12 sm:px-10">
        <div className="w-full max-w-md">
          {volverAlInicio && <VolverAlInicio />}
          <div className="mb-10 lg:hidden"><MarcaConMigaja migaja={eyebrow} /></div>
          <div className="mb-8">
            <h1 className="font-serif-display text-4xl leading-tight text-lcream sm:text-[2.75rem]">{titulo}</h1>
            {descripcion && <p className="mt-3 text-base leading-7 text-lcream/70">{descripcion}</p>}
          </div>
          {children}
          {/* Sin el panel de la marca (pantallas angostas), la comanda baja aquí para no perderse. */}
          <Comanda filas={texto.comanda} className="mt-10 lg:hidden" />
          <p className="mt-10 flex items-start gap-3 border-t border-white/10 pt-6 text-sm leading-6 text-lcream/70"><ShieldCheck className="mt-0.5 size-4 shrink-0 text-lgold" aria-hidden="true" />{texto.aviso}</p>
        </div>
      </section>
    </main>
  )
}

const entrada = 'h-13 w-full rounded-xl border border-white/12 bg-white/[0.05] pl-11 pr-4 text-lcream caret-lgold outline-none transition placeholder:text-lcream/60 hover:border-white/25 focus:border-lgold focus:ring-2 focus:ring-lgold/25 read-only:cursor-default read-only:text-lcream/75'

export function CampoAuth({ id, label, icono: Icono, ...props }: { id: string; label: string; icono: typeof LockKeyhole } & ComponentProps<'input'>) {
  return (
    <label className="flex flex-col gap-2 text-sm font-semibold" htmlFor={id}>
      {label}
      <span className="relative"><Icono className="absolute left-4 top-1/2 size-4 -translate-y-1/2 text-lcream/50" aria-hidden="true" /><input id={id} className={entrada} {...props} /></span>
    </label>
  )
}

export function CampoContrasena({ id, label, conMedidor, ...props }: { id: string; label: string; conMedidor?: boolean } & Omit<ComponentProps<'input'>, 'type'>) {
  const [ver, setVer] = useState(false)
  return (
    <div className="flex flex-col gap-2">
      <label className="flex flex-col gap-2 text-sm font-semibold" htmlFor={id}>
        {label}
        <span className="relative">
          <LockKeyhole className="absolute left-4 top-1/2 size-4 -translate-y-1/2 text-lcream/50" aria-hidden="true" />
          <input id={id} type={ver ? 'text' : 'password'} className={`${entrada} pr-12`} {...props} />
          <button type="button" onClick={() => setVer(!ver)} className="absolute right-2.5 top-1/2 grid size-9 -translate-y-1/2 place-items-center rounded-lg text-lcream/60 transition-colors hover:bg-white/10 hover:text-lcream" aria-label={ver ? 'Ocultar contraseña' : 'Mostrar contraseña'}>{ver ? <EyeOff className="size-4" aria-hidden="true" /> : <Eye className="size-4" aria-hidden="true" />}</button>
        </span>
      </label>
      {conMedidor && <MedidorSeguridad valor={String(props.value ?? '')} />}
    </div>
  )
}

const coloresMedidor = ['bg-red-400', 'bg-red-400', 'bg-amber-400', 'bg-lime-400', 'bg-emerald-400']

export function MedidorSeguridad({ valor }: { valor: string }) {
  const { puntaje, etiqueta, requisitos } = evaluarContrasena(valor)
  return (
    <div className="mt-1" aria-live="polite">
      <div className="flex items-center gap-3">
        <div className="flex flex-1 gap-1.5" role="meter" aria-label="Seguridad de la contraseña" aria-valuemin={0} aria-valuemax={4} aria-valuenow={puntaje} aria-valuetext={valor ? etiqueta : 'Sin contraseña'}>
          {[1, 2, 3, 4].map((n) => <span key={n} className={`h-1.5 flex-1 rounded-full transition-colors ${valor && puntaje >= n ? coloresMedidor[puntaje] : 'bg-white/10'}`} />)}
        </div>
        <span className="w-20 text-right text-xs font-semibold text-lcream/70">{valor ? etiqueta : ''}</span>
      </div>
      <ul className="mt-3 grid grid-cols-1 gap-1.5 text-xs sm:grid-cols-2">
        {requisitos.map((r) => <li key={r.texto} className={`flex items-center gap-2 ${r.ok ? 'text-emerald-300' : 'text-lcream/55'}`}><Check className={`size-3.5 ${r.ok ? '' : 'opacity-30'}`} aria-hidden="true" />{r.texto}</li>)}
      </ul>
    </div>
  )
}

export function BotonAuth({ cargando, textoCargando, children, ...props }: { cargando?: boolean; textoCargando?: string } & ComponentProps<'button'>) {
  return <button {...props} disabled={cargando || props.disabled} className="flex h-13 w-full items-center justify-center gap-2 rounded-full bg-lgold px-5 font-semibold text-lbg transition-[background-color,transform] duration-150 hover:bg-lgold-claro active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-60 [&_svg]:size-4">{cargando ? textoCargando ?? 'Procesando…' : children}</button>
}

export function AvisoAuth({ tono = 'error', children }: { tono?: 'error' | 'exito' | 'info'; children: ReactNode }) {
  const estilos = { error: 'border-red-400/30 bg-red-400/10 text-red-200', exito: 'border-emerald-400/30 bg-emerald-400/10 text-emerald-200', info: 'border-sky-400/30 bg-sky-400/10 text-sky-200' }[tono]
  const Icono = tono === 'error' ? CircleAlert : tono === 'exito' ? Check : Info
  return <p role={tono === 'error' ? 'alert' : 'status'} className={`flex items-start gap-2.5 rounded-xl border px-4 py-3 text-sm ${estilos}`}><Icono className="mt-0.5 size-4 shrink-0" aria-hidden="true" />{children}</p>
}

/** Bloque de estado final (éxito, enlace vencido, 403, sesión expirada) con icono y acciones. */
export function EstadoAuth({ icono: Icono, tono = 'neutral', children }: { icono: typeof LockKeyhole; tono?: 'neutral' | 'exito' | 'alerta'; children: ReactNode }) {
  const chip = { neutral: 'bg-white/10 text-lcream', exito: 'bg-emerald-400/15 text-emerald-300', alerta: 'bg-lgold/15 text-lgold' }[tono]
  return <div className="flex flex-col gap-5"><div className={`grid size-14 place-items-center rounded-2xl ${chip}`}><Icono className="size-7" aria-hidden="true" /></div>{children}</div>
}

export const enlaceSecundario = 'text-sm font-semibold text-lgold underline-offset-4 hover:text-lgold-claro hover:underline'
export const botonSecundario = 'flex h-13 w-full items-center justify-center rounded-full border border-white/20 px-5 font-semibold text-lcream transition hover:border-lgold hover:text-lgold'
