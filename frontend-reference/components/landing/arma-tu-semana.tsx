'use client'

import { motion, useReducedMotion } from 'motion/react'
import { useEffect, useRef, useState } from 'react'
import { ArrowRight, Check, RotateCcw } from 'lucide-react'
import { EVENTO_MODO, irAContacto, platillos, type Modo, type Platillo } from './menu'
import { Acento, botonTinta, ease, Encabezado, Reveal } from './ui'

const SEMANA = [
  { corto: 'LUN', largo: 'Lunes' },
  { corto: 'MAR', largo: 'Martes' },
  { corto: 'MIÉ', largo: 'Miércoles' },
  { corto: 'JUE', largo: 'Jueves' },
  { corto: 'VIE', largo: 'Viernes' },
  { corto: 'SÁB', largo: 'Sábado' },
]
const PAQUETES = [1, 2, 6] as const
type Paquete = (typeof PAQUETES)[number]

/** Tres opciones por día, rotando la carta de muestra para que cada día se sienta distinto. */
const opcionesDelDia = (i: number): Platillo[] => [platillos[i % 6], platillos[(i + 2) % 6], platillos[(i + 4) % 6]]

/** Los días que se arman: en empresa, la semana de servicio; en persona, los días del paquete (todo llega el sábado). */
function diasPara(modo: Modo, paquete: Paquete) {
  if (modo === 'empresa') return SEMANA
  return Array.from({ length: paquete }, (_, i) => ({ corto: `DÍA ${i + 1}`, largo: `Día ${i + 1}` }))
}

function Selector<T extends string | number>({ etiqueta, valor, opciones, alCambiar }: { etiqueta: string; valor: T; opciones: { valor: T; texto: string }[]; alCambiar: (v: T) => void }) {
  return (
    <div role="radiogroup" aria-label={etiqueta} className="inline-flex rounded-full bg-lbg/[0.07] p-1">
      {opciones.map((o) => {
        const activo = o.valor === valor
        return (
          <button key={String(o.valor)} type="button" role="radio" aria-checked={activo} onClick={() => alCambiar(o.valor)} className={`presionable rounded-full px-4 py-2 text-sm font-semibold sm:px-5 ${activo ? 'bg-lbg text-lcream shadow-sm' : 'text-lbg/70 hover:text-lbg'}`}>
            {o.texto}
          </button>
        )
      })}
    </div>
  )
}

/** Una línea de la comanda: se «imprime» de izquierda a derecha cuando se llena. */
function Linea({ dia, platillo }: { dia: string; platillo?: Platillo }) {
  const reducido = useReducedMotion()
  return (
    <li className="grid grid-cols-[3.6rem_1fr_auto] items-baseline gap-2 py-2.5 text-sm">
      <span className="font-mono-dato text-xs font-semibold text-lbg/60">{dia}</span>
      {platillo ? (
        <motion.span key={platillo.id} className="col-span-2 grid grid-cols-[1fr_auto] items-baseline gap-2" initial={reducido ? false : { clipPath: 'inset(0 100% 0 0)' }} animate={{ clipPath: 'inset(0 0% 0 0)' }} transition={{ duration: 0.45, ease }}>
          <span className="truncate font-medium text-lbg">{platillo.corto}</span>
          <span className="font-mono-dato text-xs text-lbg/70">{platillo.kcal} kcal</span>
        </motion.span>
      ) : (
        <span className="col-span-2 mb-1 border-b border-dashed border-lbg/25"><span className="sr-only">Sin elegir</span></span>
      )}
    </li>
  )
}

/**
 * Arma tu semana: la persona elige un platillo por día y ve cómo se llena la comanda que recibiría la cocina.
 * No calcula precios (los montos los da el servidor); al terminar, lleva el resumen al formulario de contacto.
 */
export function ArmaTuSemana() {
  const reducido = useReducedMotion()
  const [modo, setModo] = useState<Modo>('empresa')
  const [paquete, setPaquete] = useState<Paquete>(6)
  const [diaActivo, setDiaActivo] = useState(0)
  const [elecciones, setElecciones] = useState<Record<number, Platillo['id']>>({})
  const avance = useRef<ReturnType<typeof setTimeout>>(undefined)

  const dias = diasPara(modo, paquete)
  const elegidos = dias.map((_, i) => platillos.find((p) => p.id === elecciones[i]))
  const completos = elegidos.filter(Boolean).length
  const lista = completos === dias.length
  const promedio = completos ? Math.round(elegidos.reduce((s, p) => s + (p?.kcal ?? 0), 0) / completos) : 0

  // Desde «Para quién» se puede llegar aquí en modo persona.
  useEffect(() => {
    const cambiar = (e: Event) => {
      const m = (e as CustomEvent<Modo>).detail
      if (m === 'empresa' || m === 'persona') { setModo(m); setElecciones({}); setDiaActivo(0) }
    }
    window.addEventListener(EVENTO_MODO, cambiar)
    return () => { window.removeEventListener(EVENTO_MODO, cambiar); clearTimeout(avance.current) }
  }, [])

  function cambiarModo(m: Modo) { setModo(m); setElecciones({}); setDiaActivo(0) }
  function cambiarPaquete(p: Paquete) { setPaquete(p); setElecciones({}); setDiaActivo(0) }
  function reiniciar() { setElecciones({}); setDiaActivo(0) }

  function elegir(id: Platillo['id']) {
    const siguientes = { ...elecciones, [diaActivo]: id }
    setElecciones(siguientes)
    clearTimeout(avance.current)
    // Avanza solo al siguiente día pendiente, con una pausa breve para que se vea la elección.
    const pendiente = dias.findIndex((_, i) => !siguientes[i])
    if (pendiente !== -1) avance.current = setTimeout(() => setDiaActivo(pendiente), reducido ? 0 : 320)
  }

  function enviar() {
    const resumen = dias.map((d, i) => `${d.largo}: ${elegidos[i]?.nombre}`).join('\n')
    const encabezado = modo === 'empresa' ? 'Queremos EasyLunch para nuestro equipo. Así se vería una semana:' : `Me interesa el paquete de ${paquete} ${paquete === 1 ? 'día' : 'días'} con entrega el sábado:`
    irAContacto(`${encabezado}\n${resumen}`)
  }

  const opciones = opcionesDelDia(modo === 'empresa' ? diaActivo : diaActivo + 1)
  const elegidoHoy = elecciones[diaActivo]

  return (
    <section id="arma-tu-semana" aria-labelledby="arma-titulo" className="landing-papel relative overflow-hidden py-24 md:py-32">
      <div className="mx-auto max-w-7xl px-5 lg:px-8">
        <div className="flex flex-wrap items-end justify-between gap-8">
          <div id="arma-titulo"><Encabezado papel titulo={['Arma tu', <Acento key="a" papel>semana.</Acento>]} entrada="Elige un platillo por día y mira cómo se llena la comanda que recibe la cocina." /></div>
          <Reveal className="flex flex-col items-start gap-3">
            <Selector etiqueta="Para quién es" valor={modo} alCambiar={cambiarModo} opciones={[{ valor: 'empresa', texto: 'Mi empresa' }, { valor: 'persona', texto: 'Para mí' }]} />
            {modo === 'persona' && <Selector etiqueta="Tamaño del paquete" valor={paquete} alCambiar={cambiarPaquete} opciones={PAQUETES.map((p) => ({ valor: p, texto: `${p} ${p === 1 ? 'día' : 'días'}` }))} />}
          </Reveal>
        </div>

        <div className="mt-12 grid gap-10 lg:grid-cols-[1fr_24rem] lg:gap-14">
          <Reveal>
            {/* Días: pestañas con el avance marcado. */}
            <div role="tablist" aria-label="Días" className="flex gap-1.5 overflow-x-auto pb-1">
              {dias.map((d, i) => {
                const activo = i === diaActivo
                const hecho = !!elecciones[i]
                return (
                  <button key={d.corto} type="button" role="tab" id={`dia-${i}`} aria-selected={activo} aria-controls="dia-panel" onClick={() => setDiaActivo(i)} className={`presionable font-mono-dato flex min-w-[4.25rem] shrink-0 items-center justify-center gap-1.5 rounded-lg border px-3 py-2.5 text-xs font-semibold ${activo ? 'border-lbg bg-lbg text-lcream' : hecho ? 'border-lgold-deep/40 bg-lgold/15 text-lbg' : 'border-lbg/15 text-lbg/70 hover:border-lbg/40 hover:text-lbg'}`}>
                    {hecho && <Check className="size-3.5" aria-hidden="true" />}{d.corto}
                    {hecho && <span className="sr-only">, elegido</span>}
                  </button>
                )
              })}
            </div>

            <div id="dia-panel" role="tabpanel" aria-labelledby={`dia-${diaActivo}`} className="mt-6">
              <fieldset>
                <legend className="mb-4 text-base text-lbg/75">¿Qué comes el <span className="font-semibold text-lbg">{dias[diaActivo]?.largo.toLowerCase()}</span>?</legend>
                {/* Solo entrada, sin salida: cambiar de día rápido nunca deja el panel vacío. */}
                <motion.div key={`${modo}-${paquete}-${diaActivo}`} initial={reducido ? false : { opacity: 0, x: 10 }} animate={{ opacity: 1, x: 0 }} transition={{ duration: 0.24, ease }} className="grid gap-3 sm:grid-cols-3 sm:gap-4">
                    {opciones.map((p) => {
                      const marcado = elegidoHoy === p.id
                      return (
                        <label key={p.id} className={`group/opcion relative flex cursor-pointer flex-row overflow-hidden rounded-2xl bg-lcream sm:flex-col transition-[box-shadow,transform] duration-200 has-[:focus-visible]:ring-2 has-[:focus-visible]:ring-lgold-deep has-[:focus-visible]:ring-offset-2 has-[:focus-visible]:ring-offset-lpaper ${marcado ? 'shadow-[0_0_0_2px_#0e161d,0_18px_40px_-20px_rgba(14,22,29,0.6)]' : 'shadow-[0_0_0_1px_rgba(14,22,29,0.1)] hover:-translate-y-0.5 hover:shadow-[0_0_0_1px_rgba(14,22,29,0.25),0_18px_40px_-24px_rgba(14,22,29,0.5)]'}`}>
                          <input type="radio" name="platillo-del-dia" value={p.id} checked={marcado} onChange={() => elegir(p.id)} className="sr-only" />
                          <span className="relative block w-28 shrink-0 overflow-hidden sm:aspect-[4/3] sm:w-auto">
                            <img src={p.foto} alt="" loading="lazy" width={640} height={520} style={{ objectPosition: p.encuadre }} className="size-full object-cover transition-transform duration-500 ease-out group-hover/opcion:scale-[1.04]" />
                            {marcado && <span className="absolute right-2 top-2 grid size-7 sm:right-3 sm:top-3 sm:size-8 place-items-center rounded-full bg-lbg text-lgold"><Check className="size-4" aria-hidden="true" /></span>}
                          </span>
                          <span className="flex flex-1 flex-col justify-center gap-1 p-4">
                            <span className="font-semibold leading-snug text-lbg">{p.nombre}</span>
                            <span className="font-mono-dato text-xs text-lbg/65">{p.kcal} kcal · {p.etiquetas[0]}</span>
                          </span>
                        </label>
                      )
                    })}
                </motion.div>
              </fieldset>
            </div>
          </Reveal>

          {/* La comanda: lo que ve la cocina. */}
          <Reveal delay={0.1} className="lg:sticky lg:top-28 lg:self-start">
            <div className="relative">
              <div className="comanda px-6 pb-8 pt-9 shadow-[0_30px_60px_-30px_rgba(14,22,29,0.55)]">
                <div className="flex items-baseline justify-between border-b border-lbg/15 pb-3">
                  <p className="font-mono-dato text-xs font-semibold uppercase tracking-[0.18em] text-lbg">Comanda</p>
                  <p className="font-mono-dato text-xs text-lbg/60">{modo === 'empresa' ? 'Empresa · Lun–Sáb' : `Paquete · ${paquete} ${paquete === 1 ? 'día' : 'días'}`}</p>
                </div>
                <ol aria-label="Tu semana" aria-live="polite" className="divide-y divide-dotted divide-lbg/15">
                  {dias.map((d, i) => <Linea key={`${modo}-${d.corto}`} dia={d.corto} platillo={elegidos[i]} />)}
                </ol>
                <dl className="mt-2 grid grid-cols-2 gap-y-1.5 border-t border-lbg/15 pt-3 text-xs">
                  <dt className="text-lbg/65">Elegidos</dt>
                  <dd className="font-mono-dato text-right text-lbg">{completos}/{dias.length}</dd>
                  <dt className="text-lbg/65">Promedio</dt>
                  <dd className="font-mono-dato text-right text-lbg">{promedio ? `${promedio} kcal` : '—'}</dd>
                  <dt className="text-lbg/65">{modo === 'empresa' ? 'Entrega' : 'Entrega única'}</dt>
                  <dd className="font-mono-dato text-right text-lbg">{modo === 'empresa' ? 'En tu empresa' : 'Sábado'}</dd>
                  <dt className="text-lbg/65">Corte</dt>
                  <dd className="font-mono-dato text-right text-lbg">{modo === 'empresa' ? '18:00 día anterior' : 'Viernes 18:00'}</dd>
                </dl>
              </div>
              {lista && (
                <p className="sello pointer-events-none absolute -top-4 right-5 rounded-md bg-lcream/60 border-[3px] border-lgold-deep px-3 py-1.5 font-mono-dato text-sm font-semibold uppercase tracking-[0.14em] text-lgold-deep mix-blend-multiply" role="status">
                  Semana resuelta
                </p>
              )}
            </div>
            <div className="mt-6 flex flex-wrap items-center gap-4">
              <button type="button" onClick={enviar} disabled={!lista} className={`${botonTinta} disabled:cursor-not-allowed disabled:opacity-45`}>
                {modo === 'empresa' ? 'Llevar esto a mi empresa' : 'Quiero este paquete'} <ArrowRight className="size-4" aria-hidden="true" />
              </button>
              {completos > 0 && <button type="button" onClick={reiniciar} className="presionable inline-flex items-center gap-1.5 text-sm font-semibold text-lbg/70 hover:text-lbg"><RotateCcw className="size-4" aria-hidden="true" /> Empezar de nuevo</button>}
            </div>
            {!lista && <p className="mt-3 text-sm text-lbg/65">Faltan {dias.length - completos} {dias.length - completos === 1 ? 'día' : 'días'} por elegir.</p>}
          </Reveal>
        </div>
      </div>
    </section>
  )
}
