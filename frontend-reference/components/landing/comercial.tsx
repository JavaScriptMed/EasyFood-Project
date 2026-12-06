'use client'

import { ArrowRight, Play, RotateCcw } from 'lucide-react'
import { motion, useReducedMotion, useScroll, useTransform } from 'motion/react'
import { useEffect, useRef, useState } from 'react'
import { Acento, botonOro, Encabezado } from './ui'

const VIDEO = '/video/comercial.mp4'
/** Portada propia: el video no se ve hasta que la persona lo pide, así ningún cuadro suelto hace de portada. */
const PORTADA = '/para-quien/empresas.webp'

/**
 * El comercial, como una «tarjeta de cine»: crece un poco al llegar a ella, solo suena si la persona lo pide, oscurece el resto
 * mientras se reproduce y se pausa sola al salir de la vista. Nunca bloquea el scroll.
 */
export function Comercial() {
  const reducido = useReducedMotion()
  const marco = useRef<HTMLDivElement>(null)
  const video = useRef<HTMLVideoElement>(null)
  const [cerca, setCerca] = useState(false)
  const [pantallaAncha, setPantallaAncha] = useState(false)
  const [empezado, setEmpezado] = useState(false)
  const [reproduciendo, setReproduciendo] = useState(false)
  const [terminado, setTerminado] = useState(false)
  const [falla, setFalla] = useState(false)

  // El marco (que no cambia de tamaño) marca el avance; lo que crece es su contenido.
  const { scrollYProgress } = useScroll({ target: marco, offset: ['start end', 'center center'] })
  const escala = useTransform(scrollYProgress, [0, 1], [0.75, 1])
  const crece = pantallaAncha && !reducido

  useEffect(() => {
    const consulta = window.matchMedia('(min-width: 768px)')
    const medir = () => setPantallaAncha(consulta.matches)
    medir()
    consulta.addEventListener('change', medir)
    return () => consulta.removeEventListener('change', medir)
  }, [])

  // El video no se pide hasta que la persona se acerca: así no frena la carga de la página.
  useEffect(() => {
    const el = marco.current
    if (!el) return
    const aviso = new IntersectionObserver(([e]) => { if (e.isIntersecting) { setCerca(true); aviso.disconnect() } }, { rootMargin: '0px', threshold: 0.05 })
    aviso.observe(el)
    return () => aviso.disconnect()
  }, [])

  // Si deja de verse (o se presiona Escape), se pausa. En pantalla completa no.
  useEffect(() => {
    const el = marco.current
    if (!el) return
    const pausar = () => {
      const v = video.current as (HTMLVideoElement & { webkitDisplayingFullscreen?: boolean }) | null
      if (v && !v.paused && document.fullscreenElement !== v && !v.webkitDisplayingFullscreen) v.pause()
    }
    const vista = new IntersectionObserver(([e]) => { if (e.intersectionRatio < 0.35) pausar() }, { threshold: [0, 0.35] })
    vista.observe(el)
    const tecla = (e: KeyboardEvent) => { if (e.key === 'Escape') pausar() }
    window.addEventListener('keydown', tecla)
    return () => { vista.disconnect(); window.removeEventListener('keydown', tecla) }
  }, [])

  function reproducir() {
    const v = video.current
    if (!v) return
    v.currentTime = 0
    // Si todavía no carga, el cuadro de la portada no debe volverse el punto de inicio.
    if (v.readyState < 1) v.addEventListener('loadedmetadata', () => { v.currentTime = 0 }, { once: true })
    setEmpezado(true)
    setTerminado(false)
    // Lo pidió la persona, así que puede sonar; si el navegador lo impide, quedan los controles.
    v.play()?.catch(() => {})
  }

  return (
    <section id="comercial" className="relative mx-auto max-w-7xl px-5 py-16 md:py-24 lg:px-8">
      <div aria-hidden="true" data-luz={reproduciendo ? 'apagada' : 'prendida'} className={`pointer-events-none fixed inset-0 z-[44] bg-black/70 transition-opacity duration-500 ${reproduciendo ? 'opacity-100' : 'opacity-0'}`} />
      <Encabezado titulo={['EasyLunch en', <Acento key="a">dos minutos.</Acento>]} />
      <div ref={marco} className="relative z-[45] mx-auto mt-10 max-w-6xl md:mt-12">
        <motion.div style={{ scale: crece ? escala : 1 }} className="landing-brillo relative aspect-video overflow-hidden rounded-3xl bg-lbg">
          <video
            ref={video}
            src={cerca ? VIDEO : undefined}
            preload="metadata"
            playsInline
            controls={empezado && !terminado}
            aria-label="Comercial de EasyLunch para empresas"
            onPlay={() => { setEmpezado(true); setReproduciendo(true); setTerminado(false) }}
            onPause={() => setReproduciendo(false)}
            onEnded={() => { setReproduciendo(false); setTerminado(true) }}
            onError={() => { if (video.current?.getAttribute('src')) setFalla(true) }}
            className="size-full object-contain"
          />
          {falla ? (
            <p role="alert" className="absolute inset-0 grid place-items-center bg-lbg px-6 text-center text-lcream/80">No pudimos cargar el video. Recarga la página para intentarlo de nuevo.</p>
          ) : !empezado ? (
            <button type="button" onClick={reproducir} className="group absolute inset-0 overflow-hidden bg-lbg text-left outline-none focus-visible:ring-4 focus-visible:ring-inset focus-visible:ring-lgold">
              <img src={PORTADA} alt="" loading="lazy" width={900} height={600} className="absolute inset-0 size-full object-cover opacity-80 [filter:grayscale(1)_sepia(0.3)_brightness(0.7)] transition-transform duration-700 ease-out group-hover:scale-[1.03]" />
              <span aria-hidden="true" className="absolute inset-0 bg-lgold mix-blend-multiply opacity-40" />
              <span aria-hidden="true" className="absolute inset-0 bg-gradient-to-t from-lbg via-lbg/40 to-transparent" />
              <span className="absolute inset-x-6 bottom-6 flex items-end justify-between gap-4 sm:inset-x-10 sm:bottom-10">
                <span className="font-serif-display text-2xl leading-tight text-lcream sm:text-4xl">Así llega la comida<br />a tu equipo.</span>
                <span className="flex shrink-0 items-center gap-3">
                  <span className="font-mono-dato hidden text-sm text-lcream/75 sm:inline">Ver el comercial · 2 min</span>
                  <span className="grid size-14 place-items-center rounded-full bg-lgold text-lbg transition-transform duration-200 ease-out group-hover:scale-105 group-active:scale-95 sm:size-20"><Play className="ml-1 size-6 fill-current sm:size-8" aria-hidden="true" /><span className="sr-only">Ver el comercial, 2 minutos</span></span>
                </span>
              </span>
            </button>
          ) : terminado ? (
            <div className="absolute inset-0 flex flex-col items-center justify-center gap-4 bg-lbg/90 px-5 text-center">
              <p className="font-serif-display text-3xl text-lcream sm:text-5xl">¿Lo llevamos a <Acento>tu empresa?</Acento></p>
              <a href="#contacto" className={botonOro}>Quiero para mi empresa <ArrowRight className="size-4" aria-hidden="true" /></a>
              <button type="button" onClick={reproducir} className="inline-flex items-center gap-2 text-sm font-semibold text-lcream/80 transition-colors hover:text-lgold"><RotateCcw className="size-4" aria-hidden="true" /> Ver de nuevo</button>
            </div>
          ) : null}
        </motion.div>
      </div>
    </section>
  )
}
