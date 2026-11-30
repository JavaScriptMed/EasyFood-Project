import Link from 'next/link'
import { ArrowLeft } from 'lucide-react'

/** Regresa de una pantalla de acceso a la página de inicio. */
export function VolverAlInicio() {
  return (
    <Link href="/" className="mb-8 inline-flex items-center gap-2 rounded-lg border border-white/15 px-3.5 py-2 text-sm font-semibold text-white transition hover:border-[#e7b31c] hover:text-[#e7b31c] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#e7b31c]">
      <ArrowLeft className="size-4" aria-hidden="true" /> Volver al inicio
    </Link>
  )
}
