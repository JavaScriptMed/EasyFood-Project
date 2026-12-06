'use client'

import { MotionConfig } from 'motion/react'
import type { ReactNode } from 'react'

/** Respeta «menos movimiento» del sistema en todas las animaciones de la portada. */
export function Movimiento({ children }: { children: ReactNode }) {
  return <MotionConfig reducedMotion="user">{children}</MotionConfig>
}
