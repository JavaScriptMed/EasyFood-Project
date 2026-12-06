import { ArrowRight } from 'lucide-react'
import { botonTinta } from './ui'

/** Última llamada antes del pie: una frase y dos caminos. */
export function Cierre() {
  return (
    <section aria-labelledby="cierre-titulo" className="landing-papel">
      <div className="mx-auto flex max-w-7xl flex-col gap-10 px-5 py-24 md:flex-row md:items-end md:justify-between md:py-28 lg:px-8">
        <h2 id="cierre-titulo" className="font-serif-display max-w-3xl text-[2.6rem] leading-[1.02] text-lbg sm:text-6xl lg:text-7xl">
          Tu comida de mañana <em className="italic text-lgold-deep">se decide hoy.</em>
        </h2>
        <div className="flex shrink-0 flex-col gap-3 sm:flex-row md:flex-col lg:flex-row">
          <a href="#contacto" className={botonTinta}>Quiero para mi empresa <ArrowRight className="size-4" aria-hidden="true" /></a>
          <a href="#arma-tu-semana" className="presionable inline-flex items-center justify-center gap-2 rounded-full border border-lbg/30 px-7 py-3.5 text-base font-semibold text-lbg hover:border-lbg">Arma tu semana</a>
        </div>
      </div>
    </section>
  )
}
