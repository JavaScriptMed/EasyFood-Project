'use client'

import { motion, useReducedMotion, useScroll, useSpring, useTransform } from 'motion/react'
import { useRef } from 'react'
import { Truck } from 'lucide-react'
import { Acento, Encabezado, Reveal } from './ui'

const pasos = [
  { n: '01', titulo: 'Elige', texto: 'Antes de las 18:00 del día anterior, desde la app o la web.', dato: 'Corte 18:00', imagen: '/pasos/elige.webp', alt: 'Pantalla del menú semanal con los platillos del día, elegidos con el dedo' },
  { n: '02', titulo: 'Cocinan', texto: 'Comedores certificados preparan solo lo que se pidió.', dato: 'Bajo pedido', imagen: '/pasos/cocina.webp', alt: 'Cocineros con filete y gorro preparando comida en una cocina industrial' },
  { n: '03', titulo: 'Recibe', texto: 'En tu empresa, de lunes a sábado; en tu casa, el sábado.', dato: 'Lun – Sáb', imagen: '/pasos/entrega.webp', alt: 'Repartidor de EasyLunch entregando la comida en una puerta' },
]

/** Ilustración en duotono: se lleva a la paleta de la marca para que no compita con las fotos de los platillos. */
function Ilustracion({ src, alt }: { src: string; alt: string }) {
  return (
    <div className="relative aspect-[4/3] overflow-hidden rounded-2xl bg-lsurface">
      <img src={src} alt={alt} loading="lazy" width={800} height={598} className="size-full object-cover opacity-90 [filter:grayscale(1)_sepia(0.35)_contrast(1.05)_brightness(0.92)]" />
      <div aria-hidden="true" className="pointer-events-none absolute inset-0 bg-lgold mix-blend-multiply opacity-55" />
      <div aria-hidden="true" className="pointer-events-none absolute inset-0 ring-1 ring-inset ring-lgold/25 rounded-2xl" />
    </div>
  )
}

export function ComoFunciona() {
  const reducido = useReducedMotion()
  const lista = useRef<HTMLOListElement>(null)
  // La línea dorada avanza con el scroll y la camioneta la recorre: el único movimiento con autor de la sección.
  const { scrollYProgress } = useScroll({ target: lista, offset: ['start 0.85', 'end 0.55'] })
  const avance = useSpring(scrollYProgress, { stiffness: 120, damping: 30, restDelta: 0.001 })
  const izquierda = useTransform(avance, (v) => `calc(${v * 100}% - ${v * 2}rem)`)

  return (
    <section id="como-funciona" className="relative mx-auto max-w-7xl px-5 py-24 md:py-32 lg:px-8">
      <Encabezado titulo={['Del menú a tu mesa,', <Acento key="a">sin perseguir a nadie.</Acento>]} />

      <div className="relative mt-14 md:mt-20">
        {/* Riel de la camioneta (solo en pantallas anchas, donde los pasos van en fila). */}
        <div aria-hidden="true" className="absolute inset-x-0 top-4 hidden h-8 md:block">
          <div className="absolute inset-x-0 top-1/2 h-px bg-lcream/15" />
          <motion.div className="absolute left-0 top-1/2 h-px w-full origin-left bg-lgold" style={{ scaleX: reducido ? 1 : avance }} />
          <motion.span className="absolute top-0 grid size-8 place-items-center rounded-full bg-lgold text-lbg" style={{ left: reducido ? 'calc(100% - 2rem)' : izquierda }}>
            <Truck className="size-4" />
          </motion.span>
        </div>

        <ol ref={lista} className="grid gap-12 md:grid-cols-3 md:gap-8 md:pt-20">
          {pasos.map((paso, i) => (
            <li key={paso.n}>
              <Reveal delay={i * 0.1}>
                <div className="flex items-baseline justify-between border-t border-lcream/15 pt-4 md:border-t-0 md:pt-0">
                  <span className="font-mono-dato text-sm text-lgold">{paso.n}</span>
                  <span className="font-mono-dato text-xs uppercase tracking-[0.14em] text-lcream/55">{paso.dato}</span>
                </div>
                <h3 className="mt-3 font-serif-display text-4xl text-lcream">{paso.titulo}</h3>
                <p className="mt-3 max-w-xs text-base leading-7 text-lcream/75">{paso.texto}</p>
                <div className="mt-6"><Ilustracion src={paso.imagen} alt={paso.alt} /></div>
              </Reveal>
            </li>
          ))}
        </ol>
      </div>
    </section>
  )
}
