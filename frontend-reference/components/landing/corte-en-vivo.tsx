'use client'

import { useEffect, useState } from 'react'

/** Guadalajara está en UTC−6 todo el año (México dejó el horario de verano en 2022). */
const DESFASE_MS = 6 * 60 * 60 * 1000
const DIAS = ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado']
const HORA_DE_CORTE = 18

/**
 * El siguiente día de servicio que todavía acepta pedidos y cuánto falta para su corte.
 * Regla del negocio: se entrega de lunes a sábado y se pide antes de las 18:00 (Guadalajara) del día anterior.
 * Solo informa: no decide nada del pedido, eso lo valida el servidor.
 */
export function siguienteCorte(ahora: number) {
  // Se trabaja con la hora de Guadalajara leída con los métodos UTC del objeto desplazado.
  const local = new Date(ahora - DESFASE_MS)
  const hoy = Date.UTC(local.getUTCFullYear(), local.getUTCMonth(), local.getUTCDate())
  for (let k = 1; k <= 8; k++) {
    const entrega = new Date(hoy + k * 86_400_000)
    if (entrega.getUTCDay() === 0) continue
    const corteLocal = hoy + (k - 1) * 86_400_000 + HORA_DE_CORTE * 3_600_000
    const corte = corteLocal + DESFASE_MS
    if (ahora < corte) return { dia: DIAS[entrega.getUTCDay()], fecha: entrega.getUTCDate(), restante: corte - ahora, esManana: k === 1 }
  }
  return null
}

const dos = (n: number) => String(n).padStart(2, '0')

function formato(ms: number) {
  const s = Math.max(0, Math.floor(ms / 1000))
  return `${dos(Math.floor(s / 3600))}:${dos(Math.floor((s % 3600) / 60))}:${dos(s % 60)}`
}

/** Tira de comanda con el corte de hoy. Se calcula después de montar para que el servidor y el navegador pinten lo mismo. */
export function CorteEnVivo() {
  const [ahora, setAhora] = useState<number | null>(null)

  useEffect(() => {
    setAhora(Date.now())
    const reloj = setInterval(() => setAhora(Date.now()), 1000)
    return () => clearInterval(reloj)
  }, [])

  const corte = ahora === null ? null : siguienteCorte(ahora)

  return (
    <div className="inline-flex flex-wrap items-center gap-x-4 gap-y-1 rounded-xl border border-lgold/30 bg-lsurface/80 px-4 py-3 backdrop-blur-sm">
      <span className="size-2 rounded-full bg-lgold shadow-[0_0_0_4px_rgba(224,168,19,0.18)]" aria-hidden="true" />
      <p className="text-sm text-lcream/80">
        {corte ? (
          <>
            Pedidos para el <span className="font-semibold text-lcream">{corte.dia} {corte.fecha}</span> cierran en{' '}
            <span className="font-mono-dato font-medium text-lgold" aria-hidden="true">{formato(corte.restante)}</span>
            <span className="sr-only">{Math.floor(corte.restante / 3_600_000)} horas</span>
          </>
        ) : (
          <>Pedidos de mañana: cierre a las <span className="font-mono-dato font-medium text-lgold">18:00</span></>
        )}
      </p>
    </div>
  )
}
