'use client'

import { motion, useReducedMotion } from 'motion/react'
import { ArrowRight, MapPin } from 'lucide-react'
import { BowlHero } from './bowl-hero'
import { CorteEnVivo } from './corte-en-vivo'
import { PolvoDorado } from './particulas-hero'
import { Acento, botonContorno, botonOro, ease, LineasMascara, Magnetico } from './ui'

export function Hero() {
  const reducido = useReducedMotion()
  const aparece = (delay: number) => (reducido ? {} : { initial: { opacity: 0, y: 16 }, animate: { opacity: 1, y: 0 }, transition: { duration: 0.7, ease, delay } })

  return (
    <section id="inicio" className="relative isolate flex min-h-[100svh] items-center overflow-hidden">
      <PolvoDorado />
      <div className="relative mx-auto grid w-full max-w-7xl items-center gap-12 px-5 pb-16 pt-28 lg:grid-cols-[1.1fr_0.9fr] lg:gap-8 lg:px-8 lg:pb-24 lg:pt-32">
        <div>
          <h1 className="font-serif-display text-[3.1rem] leading-[0.98] text-lcream sm:text-7xl lg:text-[5.4rem] xl:text-[6.2rem]">
            <LineasMascara alMontar delay={0.1} lineas={['Tu comida', 'de la semana,', <Acento key="r">resuelta.</Acento>]} />
          </h1>
          {/* El párrafo aparece sin desvanecerse: es el texto más grande de la vista en celular y no debe retrasar el pintado. */}
          <p className="mt-7 max-w-lg text-lg leading-8 text-lcream/80 sm:text-xl sm:leading-9">Comedores certificados cocinan; nosotros la llevamos a tu empresa o a tu casa.</p>
          <motion.div {...aparece(0.45)} className="mt-9 flex flex-col gap-3 sm:flex-row sm:items-center sm:gap-4">
            <Magnetico className="block w-full sm:inline-block sm:w-auto"><a href="#contacto" className={`${botonOro} w-full sm:w-auto`}>Quiero para mi empresa <ArrowRight className="size-4" aria-hidden="true" /></a></Magnetico>
            <a href="#arma-tu-semana" className={`${botonContorno} w-full sm:w-auto`}>Arma tu semana</a>
          </motion.div>
          <motion.div {...aparece(0.6)} className="mt-10 flex flex-col items-start gap-4">
            <CorteEnVivo />
            <p className="flex items-center gap-2 text-sm text-lcream/65"><MapPin className="size-4 text-lgold" aria-hidden="true" /> Guadalajara · Lunes a sábado</p>
          </motion.div>
        </div>

        <motion.div {...(reducido ? {} : { initial: { opacity: 0, scale: 0.96 }, animate: { opacity: 1, scale: 1 }, transition: { duration: 0.9, ease, delay: 0.2 } })}>
          <BowlHero />
        </motion.div>
      </div>
    </section>
  )
}
