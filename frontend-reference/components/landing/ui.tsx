'use client'

import { motion, useInView, useMotionValue, useReducedMotion, useSpring } from 'motion/react'
import { useRef, type PointerEvent, type ReactNode } from 'react'

/** Salida exponencial: arranca rápido y se asienta suave. La misma curva que `--ease-salida` en el CSS. */
export const ease = [0.23, 1, 0.32, 1] as const
const viewport = { once: true, margin: '0px 0px -12% 0px' } as const

/** Aparece desplazándose suave. Solo usa transform y opacity. */
export function Reveal({ children, delay = 0, className = '', y = 20 }: { children: ReactNode; delay?: number; className?: string; y?: number }) {
  const reducido = useReducedMotion()
  if (reducido) return <div className={className}>{children}</div>
  return <motion.div className={className} initial={{ opacity: 0, y }} whileInView={{ opacity: 1, y: 0 }} viewport={viewport} transition={{ duration: 0.7, ease, delay }}>{children}</motion.div>
}

/** Texto por líneas con efecto de máscara: cada línea sube desde debajo de su caja. */
export function LineasMascara({ lineas, className = '', lineaClassName = '', delay = 0, alMontar = false }: { lineas: ReactNode[]; className?: string; lineaClassName?: string; delay?: number; alMontar?: boolean }) {
  const reducido = useReducedMotion()
  // Se observa el contenedor y no cada línea: la línea arranca recortada por su máscara y el detector la daría siempre por no visible.
  const caja = useRef<HTMLSpanElement>(null)
  const visto = useInView(caja, { once: true, margin: '0px 0px -12% 0px' })
  return (
    <span ref={caja} className={`block ${className}`}>
      {lineas.map((linea, i) => (
        <span key={i} className="block overflow-hidden pb-[0.16em] -mb-[0.16em]">
          {reducido ? (
            <span className={`block ${lineaClassName}`}>{linea}</span>
          ) : (
            <motion.span className={`block ${lineaClassName}`} initial={{ y: '110%' }} animate={{ y: alMontar || visto ? 0 : '110%' }} transition={{ duration: 0.8, ease, delay: delay + i * 0.09 }}>{linea}</motion.span>
          )}
        </span>
      ))}
    </span>
  )
}

/** Acento del titular: cursiva en dorado (en papel, el dorado profundo para que se lea). */
export function Acento({ children, papel = false }: { children: ReactNode; papel?: boolean }) {
  return <em className={`italic ${papel ? 'text-lgold-deep' : 'text-lgold'}`}>{children}</em>
}

/** Encabezado de sección: titular serif con máscara y, si hace falta, una entrada corta debajo. Sin antetítulo. */
export function Encabezado({ titulo, entrada, papel = false, className = '' }: { titulo: ReactNode[]; entrada?: ReactNode; papel?: boolean; className?: string }) {
  return (
    <div className={className}>
      <h2 className={`font-serif-display text-[2.5rem] leading-[1.02] sm:text-6xl lg:text-[4.25rem] ${papel ? 'text-lbg' : 'text-lcream'}`}><LineasMascara lineas={titulo} /></h2>
      {entrada && <Reveal delay={0.1}><p className={`mt-5 max-w-xl text-lg leading-8 ${papel ? 'text-lbg/75' : 'text-lcream/75'}`}>{entrada}</p></Reveal>}
    </div>
  )
}

/** El elemento se acerca al cursor. Solo con ratón; en pantallas táctiles no hace nada. */
export function Magnetico({ children, className = '' }: { children: ReactNode; className?: string }) {
  const reducido = useReducedMotion()
  const x = useMotionValue(0)
  const y = useMotionValue(0)
  const sx = useSpring(x, { stiffness: 220, damping: 20, mass: 0.4 })
  const sy = useSpring(y, { stiffness: 220, damping: 20, mass: 0.4 })
  if (reducido) return <div className={className}>{children}</div>

  function mover(e: PointerEvent<HTMLDivElement>) {
    if (e.pointerType !== 'mouse') return
    const r = e.currentTarget.getBoundingClientRect()
    x.set((e.clientX - (r.left + r.width / 2)) * 0.18)
    y.set((e.clientY - (r.top + r.height / 2)) * 0.26)
  }
  function soltar() { x.set(0); y.set(0) }

  return <motion.div className={className} style={{ x: sx, y: sy }} onPointerMove={mover} onPointerLeave={soltar}>{children}</motion.div>
}

/** Botón principal (dorado) y secundario (contorno). Se usan como clases para enlaces y botones por igual. */
export const botonOro = 'presionable inline-flex items-center justify-center gap-2 rounded-full bg-lgold px-7 py-3.5 text-base font-semibold text-lbg hover:bg-lgold-claro'
export const botonContorno = 'presionable inline-flex items-center justify-center gap-2 rounded-full border border-lcream/35 px-7 py-3.5 text-base font-semibold text-lcream hover:border-lgold hover:text-lgold'
export const botonTinta = 'presionable inline-flex items-center justify-center gap-2 rounded-full bg-lbg px-7 py-3.5 text-base font-semibold text-lcream hover:bg-lsurface'
