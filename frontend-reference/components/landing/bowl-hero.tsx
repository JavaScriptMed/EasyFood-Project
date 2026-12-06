'use client'

import { motion, useMotionValue, useReducedMotion, useSpring } from 'motion/react'
import { useEffect, useRef } from 'react'

/** El bowl de EasyLunch con resplandor ámbar, flotando suave y con una inclinación leve que sigue al cursor. */
export function BowlHero() {
  const reducido = useReducedMotion()
  const caja = useRef<HTMLDivElement>(null)
  const nx = useMotionValue(0)
  const ny = useMotionValue(0)
  const rotY = useSpring(nx, { stiffness: 60, damping: 16 })
  const rotX = useSpring(ny, { stiffness: 60, damping: 16 })

  useEffect(() => {
    if (reducido) return
    const mover = (e: PointerEvent) => {
      if (e.pointerType !== 'mouse' || !caja.current) return
      const r = caja.current.getBoundingClientRect()
      const x = (e.clientX - (r.left + r.width / 2)) / window.innerWidth
      const y = (e.clientY - (r.top + r.height / 2)) / window.innerHeight
      nx.set(Math.max(-1, Math.min(1, x * 2)) * 7)
      ny.set(Math.max(-1, Math.min(1, y * 2)) * -5)
    }
    window.addEventListener('pointermove', mover, { passive: true })
    return () => window.removeEventListener('pointermove', mover)
  }, [reducido, nx, ny])

  return (
    <div ref={caja} className="relative mx-auto aspect-[1/0.9] w-full max-w-[36rem] [perspective:1400px]">
      <div aria-hidden="true" className="absolute left-1/2 top-1/2 aspect-square w-[105%] -translate-x-1/2 -translate-y-1/2 rounded-full bg-[radial-gradient(closest-side,rgba(240,187,44,0.55),rgba(224,168,19,0.18)_45%,transparent_72%)]" />
      <div aria-hidden="true" className="absolute left-1/2 top-[70%] h-[9%] w-[70%] -translate-x-1/2 rounded-[50%] bg-black/55 blur-2xl" />
      {/* Anillo fino: la «mesa» del plato. */}
      <div aria-hidden="true" className="absolute left-1/2 top-1/2 aspect-square w-[92%] -translate-x-1/2 -translate-y-1/2 rounded-full border border-lgold/20" />

      <motion.div style={reducido ? undefined : { rotateX: rotX, rotateY: rotY, transformStyle: 'preserve-3d' }} className="absolute inset-0">
        <div className="landing-flotar absolute left-1/2 top-1/2 w-[94%] -translate-x-1/2 -translate-y-1/2">
          <img src="/hero/bowl.webp" alt="Bowl con pollo deshebrado, aguacate, frijoles negros, elote y cebada" width={900} height={669} fetchPriority="high" className="w-full select-none drop-shadow-[0_40px_50px_rgba(0,0,0,0.55)]" draggable={false} />
        </div>
      </motion.div>
    </div>
  )
}
