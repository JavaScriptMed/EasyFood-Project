import Link from 'next/link'
import { ArrowLeft } from 'lucide-react'

/** Regresa de una pantalla de acceso a la página de inicio. */
export function VolverAlInicio() {
  return (
    <Link href="/" className="mb-8 inline-flex items-center gap-2 rounded-full border border-white/15 px-4 py-2 text-sm font-semibold text-lcream transition-colors hover:border-lgold hover:text-lgold focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-lgold">
      <ArrowLeft className="size-4" aria-hidden="true" /> Volver al inicio
    </Link>
  )
}
