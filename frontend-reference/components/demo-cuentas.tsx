'use client'

import { useEffect, useState } from 'react'
import Link from 'next/link'
import { usePathname } from 'next/navigation'
import { Check, Copy, KeyRound } from 'lucide-react'
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { USAR_MOCK } from '@/lib/config'

/** Cuentas de la demo: en modo maqueta el correo decide el portal y cualquier contraseña funciona; esta es la sugerida. */
export const CONTRASENA_DEMO = 'Demo1234'
const CUENTAS = [
  { portal: 'Administración', correo: 'admin@easylunch.test', detalle: 'Pedidos, rutas, empresas, comedores y soporte', href: '/login' },
  { portal: 'Soporte', correo: 'soporte@easylunch.test', detalle: 'Tickets e incidencias (entra por Administración)', href: '/login' },
  { portal: 'Empresas', correo: 'rrhh@nexo.test', detalle: 'Recursos humanos: equipo, consumo y facturas', href: '/empresas/login' },
  { portal: 'Comedores', correo: 'comedor@easylunch.test', detalle: 'Platillos, producción y pagos', href: '/comedores/login' },
] as const

const LLAVE = 'easylunch-demo-visto'

function Copiar({ texto, etiqueta }: { texto: string; etiqueta: string }) {
  const [copiado, setCopiado] = useState(false)
  return (
    <button
      type="button"
      aria-label={`Copiar ${etiqueta}`}
      onClick={() => { void navigator.clipboard?.writeText(texto).then(() => { setCopiado(true); setTimeout(() => setCopiado(false), 1500) }) }}
      className="grid size-8 shrink-0 place-items-center rounded-lg border border-white/15 text-lcream/80 outline-none transition-colors hover:border-lgold hover:text-lgold focus-visible:ring-2 focus-visible:ring-lgold"
    >
      {copiado ? <Check className="size-4 text-emerald-400" aria-hidden="true" /> : <Copy className="size-4" aria-hidden="true" />}
    </button>
  )
}

/** Ventana con las cuentas de prueba + botón fijo para reabrirla. Se abre sola una vez por sesión en la portada. */
export function DemoCuentas() {
  const [abierto, setAbierto] = useState(false)
  const ruta = usePathname()
  // El botón fijo solo estorba menos en la portada y en las pantallas de inicio de sesión; dentro de los paneles no se muestra.
  const mostrarBoton = ruta === '/' || ruta.endsWith('/login')

  useEffect(() => {
    if (!USAR_MOCK) return
    if (window.location.pathname === '/' && !sessionStorage.getItem(LLAVE)) {
      sessionStorage.setItem(LLAVE, '1')
      setAbierto(true)
    }
  }, [])

  if (!USAR_MOCK) return null

  return (
    <>
      {mostrarBoton && <button
        type="button"
        onClick={() => setAbierto(true)}
        className="fixed bottom-5 left-5 z-40 inline-flex items-center gap-2 rounded-full border border-lgold/60 bg-lbg/90 px-4 py-2.5 text-sm font-semibold text-lcream shadow-lg backdrop-blur outline-none transition-colors hover:bg-lgold hover:text-lbg focus-visible:ring-2 focus-visible:ring-lgold"
      >
        <KeyRound className="size-4" aria-hidden="true" /> Cuentas demo
      </button>}

      <Dialog open={abierto} onOpenChange={setAbierto}>
        <DialogContent className="max-w-lg border border-lgold/40 bg-lbg text-lcream sm:max-w-lg">
          <DialogHeader>
            <DialogTitle className="font-heading text-xl text-lcream">Prueba EasyLunch · demo</DialogTitle>
            <DialogDescription className="text-lcream/70">
              Esto es una demostración con datos de ejemplo, sin servidor. Entra con cualquiera de estas cuentas para recorrer cada portal.
            </DialogDescription>
          </DialogHeader>

          <ul className="grid gap-2">
            {CUENTAS.map((c) => (
              <li key={c.correo} className="rounded-xl border border-white/10 bg-white/5 p-3">
                <div className="flex items-center justify-between gap-3">
                  <span className="text-xs font-bold uppercase tracking-[0.16em] text-lgold">{c.portal}</span>
                  <Link href={c.href} onClick={() => setAbierto(false)} className="text-xs font-semibold text-lcream underline-offset-4 hover:text-lgold hover:underline">Ir a iniciar sesión →</Link>
                </div>
                <div className="mt-2 flex items-center justify-between gap-2">
                  <span className="min-w-0 break-all font-mono text-sm">{c.correo}</span>
                  <Copiar texto={c.correo} etiqueta={`correo de ${c.portal}`} />
                </div>
                <p className="mt-1 text-xs text-lcream/60">{c.detalle}</p>
              </li>
            ))}
          </ul>

          <div className="flex items-center justify-between gap-3 rounded-xl border border-lgold/40 bg-lgold/10 p-3">
            <div>
              <p className="text-xs font-bold uppercase tracking-[0.16em] text-lgold">Contraseña (para todas)</p>
              <p className="mt-1 font-mono text-base">{CONTRASENA_DEMO}</p>
            </div>
            <Copiar texto={CONTRASENA_DEMO} etiqueta="contraseña" />
          </div>
          <p className="text-xs text-lcream/50">Los cambios que hagas no se guardan en ningún servidor.</p>
        </DialogContent>
      </Dialog>
    </>
  )
}
