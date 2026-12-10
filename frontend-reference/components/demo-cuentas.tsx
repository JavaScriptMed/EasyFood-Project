'use client'

import { useEffect, useState } from 'react'
import { usePathname } from 'next/navigation'
import { ArrowRight, Building2, Check, ChefHat, Copy, Eye, Smartphone, LayoutDashboard, LoaderCircle, LogOut, PlayCircle, UserRound, type LucideIcon } from 'lucide-react'
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { entrarADemo } from '@/lib/auth'
import { DEMO_PUBLICA, USAR_MOCK } from '@/lib/config'
import { cerrarSesion, esSesionDemo } from '@/lib/sesion'
import type { Portal } from '@/lib/types'

/** Un botón por portal: con un clic entra en solo lectura con una cuenta de ejemplo. */
const OPCIONES: { portal: Portal; rol: string; detalle: string; icono: LucideIcon }[] = [
  { portal: 'admin', rol: 'Administración', detalle: 'Pedidos del día, rutas de reparto, empresas, comedores y soporte.', icono: LayoutDashboard },
  { portal: 'empresas', rol: 'Empresa (RR. HH.)', detalle: 'Su equipo, el consumo del mes y las facturas.', icono: Building2 },
  { portal: 'comedores', rol: 'Comedor', detalle: 'Sus platillos, la producción de mañana y sus pagos.', icono: ChefHat },
  { portal: 'empleados', rol: 'Empleado', detalle: 'Elige su comida de la semana antes del corte.', icono: UserRound },
]

/**
 * Cuentas de ejemplo para las apps móviles (repartidor y cliente no tienen portal web). La contraseña no está en el
 * código: llega por NEXT_PUBLIC_DEMO_CONTRASENA_APPS al compilar; si no está, esta parte no se muestra.
 * El backend impide que estas cuentas cambien su perfil o sus datos de acceso.
 */
const CONTRASENA_APPS = (process.env.NEXT_PUBLIC_DEMO_CONTRASENA_APPS ?? '').trim()
const CUENTAS_APPS = [
  { app: 'App de repartidor', correo: 'repartidor.ejemplo@easylunch.test' },
  { app: 'App de cliente', correo: 'cliente.app@easylunch.test' },
  { app: 'Empleado (app o web)', correo: 'empleado.ejemplo@easylunch.test' },
] as const

const LLAVE = 'easylunch-demo-visto'

function Copiar({ texto, etiqueta }: { texto: string; etiqueta: string }) {
  const [copiado, setCopiado] = useState(false)
  return (
    <button
      type="button"
      aria-label={`Copiar ${etiqueta}`}
      onClick={() => { void navigator.clipboard?.writeText(texto).then(() => { setCopiado(true); setTimeout(() => setCopiado(false), 1500) }) }}
      className="grid size-7 shrink-0 place-items-center rounded-md border border-white/15 text-lcream/70 outline-none transition-colors hover:border-lgold hover:text-lgold focus-visible:ring-2 focus-visible:ring-lgold"
    >
      {copiado ? <Check className="size-3.5 text-emerald-400" aria-hidden="true" /> : <Copy className="size-3.5" aria-hidden="true" />}
    </button>
  )
}
/** Con el backend real la demo es de solo lectura; en la maqueta no hay servidor y nada se guarda al recargar. */
const AVISO = USAR_MOCK
  ? 'Son datos de ejemplo y no hay servidor: puedes probar todo, pero nada se guarda al recargar.'
  : 'Son datos de ejemplo y la demo es de solo lectura: puedes recorrer todo, pero no se guardan cambios.'
const ETIQUETA = USAR_MOCK ? 'datos de ejemplo' : 'solo lectura, datos de ejemplo'

/** Ventana «Probar la demo» + botón fijo para abrirla (portada y logins) + aviso de solo lectura dentro de los paneles. */
export function DemoCuentas() {
  const [abierto, setAbierto] = useState(false)
  const [entrando, setEntrando] = useState<Portal | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [enDemo, setEnDemo] = useState(false)
  const ruta = usePathname()
  // El botón fijo solo en la portada y en las pantallas de inicio de sesión; dentro de los paneles va el aviso de demo.
  const mostrarBoton = ruta === '/' || ruta.endsWith('/login')

  useEffect(() => { setEnDemo(esSesionDemo()) }, [ruta])

  useEffect(() => {
    if (!DEMO_PUBLICA) return
    if (window.location.pathname === '/' && !sessionStorage.getItem(LLAVE)) {
      sessionStorage.setItem(LLAVE, '1')
      setAbierto(true)
    }
    const abrir = () => setAbierto(true)
    window.addEventListener('easylunch:abrir-demo', abrir)
    return () => window.removeEventListener('easylunch:abrir-demo', abrir)
  }, [])

  if (!DEMO_PUBLICA) return null

  async function probar(portal: Portal) {
    setError(null)
    setEntrando(portal)
    const resultado = await entrarADemo(portal)
    if (resultado.estado === 'ok') { window.location.href = resultado.destino; return }
    setEntrando(null)
    setError(resultado.mensaje)
  }

  function salirDeLaDemo() {
    cerrarSesion()
    window.location.href = '/'
  }

  return (
    <>
      {mostrarBoton && (
        <button
          type="button"
          onClick={() => setAbierto(true)}
          className="fixed bottom-5 left-5 z-40 inline-flex items-center gap-2 rounded-full border border-lgold/60 bg-lbg/90 px-4 py-2.5 text-sm font-semibold text-lcream shadow-lg backdrop-blur outline-none transition-colors hover:bg-lgold hover:text-lbg focus-visible:ring-2 focus-visible:ring-lgold"
        >
          <PlayCircle className="size-4" aria-hidden="true" /> Probar la demo
        </button>
      )}

      {enDemo && !mostrarBoton && (
        <div role="status" className="fixed bottom-4 left-1/2 z-50 flex -translate-x-1/2 items-center gap-3 rounded-full border border-lgold/50 bg-lbg/95 py-1.5 pl-4 pr-1.5 text-xs text-lcream shadow-lg backdrop-blur">
          <Eye className="size-3.5 text-lgold" aria-hidden="true" />
          <span><strong className="font-semibold text-lgold">Demo</strong> · {ETIQUETA}</span>
          <button type="button" onClick={salirDeLaDemo} className="inline-flex items-center gap-1 rounded-full border border-white/15 px-3 py-1 font-semibold outline-none transition-colors hover:border-lgold hover:text-lgold focus-visible:ring-2 focus-visible:ring-lgold">
            <LogOut className="size-3.5" aria-hidden="true" /> Salir
          </button>
        </div>
      )}

      <Dialog open={abierto} onOpenChange={(v) => { if (!entrando) setAbierto(v) }}>
        <DialogContent className="max-w-lg border border-lgold/40 bg-lbg text-lcream sm:max-w-lg">
          <DialogHeader>
            <DialogTitle className="font-heading text-xl text-lcream">Prueba EasyLunch</DialogTitle>
            <DialogDescription className="text-lcream/70">
              Elige un rol y entra con un clic. Cada uno ve un portal distinto del mismo sistema.
            </DialogDescription>
          </DialogHeader>

          <ul className="grid gap-2">
            {OPCIONES.map(({ portal, rol, detalle, icono: Icono }) => (
              <li key={portal}>
                <button
                  type="button"
                  disabled={entrando !== null}
                  onClick={() => void probar(portal)}
                  className="group flex w-full items-center gap-3 rounded-xl border border-white/10 bg-white/5 p-3 text-left outline-none transition-colors hover:border-lgold/60 hover:bg-lgold/10 focus-visible:ring-2 focus-visible:ring-lgold disabled:opacity-60"
                >
                  <span className="grid size-10 shrink-0 place-items-center rounded-lg bg-lgold/15 text-lgold">
                    {entrando === portal ? <LoaderCircle className="size-5 animate-spin" aria-hidden="true" /> : <Icono className="size-5" aria-hidden="true" />}
                  </span>
                  <span className="min-w-0 flex-1">
                    <span className="block text-sm font-semibold">Probar como {rol}</span>
                    <span className="block text-xs text-lcream/60">{detalle}</span>
                  </span>
                  <ArrowRight className="size-4 shrink-0 text-lcream/40 transition-colors group-hover:text-lgold" aria-hidden="true" />
                </button>
              </li>
            ))}
          </ul>

          {CONTRASENA_APPS && (
            <details className="rounded-xl border border-white/10 bg-white/5 p-3 text-sm">
              <summary className="flex cursor-pointer items-center gap-2 font-semibold outline-none focus-visible:ring-2 focus-visible:ring-lgold">
                <Smartphone className="size-4 text-lgold" aria-hidden="true" /> Cuentas para las apps móviles
              </summary>
              <ul className="mt-3 grid gap-2">
                {CUENTAS_APPS.map((c) => (
                  <li key={c.correo} className="flex items-center justify-between gap-2">
                    <span className="min-w-0">
                      <span className="block text-xs text-lcream/55">{c.app}</span>
                      <span className="block break-all font-mono text-xs">{c.correo}</span>
                    </span>
                    <Copiar texto={c.correo} etiqueta={`correo de ${c.app}`} />
                  </li>
                ))}
                <li className="flex items-center justify-between gap-2 border-t border-white/10 pt-2">
                  <span>
                    <span className="block text-xs text-lcream/55">Contraseña (las tres)</span>
                    <span className="block font-mono text-xs">{CONTRASENA_APPS}</span>
                  </span>
                  <Copiar texto={CONTRASENA_APPS} etiqueta="contraseña" />
                </li>
              </ul>
              <p className="mt-2 text-xs text-lcream/50">Son cuentas de ejemplo: puedes usarlas, pero no cambiar su contraseña ni su perfil.</p>
            </details>
          )}

          {error && <p role="alert" className="rounded-lg border border-red-400/40 bg-red-500/10 px-3 py-2 text-sm text-red-200">{error}</p>}
          <p className="flex items-start gap-2 text-xs text-lcream/55">
            <Eye className="mt-0.5 size-3.5 shrink-0" aria-hidden="true" />
            {AVISO}
          </p>
        </DialogContent>
      </Dialog>
    </>
  )
}
