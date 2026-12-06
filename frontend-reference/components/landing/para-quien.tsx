'use client'

import { ArrowRight, Building2, House, UtensilsCrossed, type LucideIcon } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { EVENTO_MODO, irAContacto } from './menu'
import { Acento, botonTinta, Encabezado, Reveal } from './ui'

type Fila = { id: string; titulo: string; texto: string; datos: string[]; cta: string; accion: () => void; foto: string; alt: string; posicion: string; Icono: LucideIcon }

function armarParaMi() {
  window.dispatchEvent(new CustomEvent(EVENTO_MODO, { detail: 'persona' }))
  document.getElementById('arma-tu-semana')?.scrollIntoView({ behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'start' })
}

const filas: Fila[] = [
  { id: 'empresas', titulo: 'Empresas', texto: 'Comida diaria en tu oficina y una sola factura al mes. Tú decides cuánto cubre la empresa y cuánto cada persona.', datos: ['Subsidio de 0 a 100 %', 'Una factura al mes', 'Lunes a sábado'], cta: 'Quiero para mi empresa', accion: () => irAContacto('Somos una empresa y queremos EasyLunch para nuestro equipo.'), foto: '/para-quien/empresas.webp', alt: 'Equipo de una empresa comiendo juntos en la sala de juntas', posicion: '62% 50%', Icono: Building2 },
  { id: 'comedores', titulo: 'Comedores', texto: 'Más clientes con un contrato de seis meses y compra mínima. Cocinas solo lo que se pidió el día anterior.', datos: ['Contrato de 6 meses', 'Compra mínima', 'Pedidos con un día de anticipación'], cta: 'Sumar mi comedor', accion: () => irAContacto('Tengo un comedor y me interesa cocinar para EasyLunch.'), foto: '/para-quien/comedores.webp', alt: 'Cocineros con guantes preparando platillos en una cocina industrial', posicion: '30% 50%', Icono: UtensilsCrossed },
  { id: 'personas', titulo: 'Personas', texto: 'Paquetes de 1, 2 o 6 días, de una a tres comidas por día. Todo llega junto el sábado.', datos: ['1, 2 o 6 días', '1 a 3 comidas por día', 'Entrega el sábado'], cta: 'Arma tu paquete', accion: armarParaMi, foto: '/para-quien/personas.webp', alt: 'Una pareja cenando en casa a la luz de una vela', posicion: '18% 50%', Icono: House },
]

/** La foto de la fila; si falla, un marcador con el icono en lugar del icono roto del navegador. */
function Foto({ src, alt, posicion, Icono }: { src: string; alt: string; posicion: string; Icono: LucideIcon }) {
  const [falla, setFalla] = useState(false)
  const img = useRef<HTMLImageElement>(null)
  useEffect(() => { if (img.current?.complete && img.current.naturalWidth === 0) setFalla(true) }, [])
  if (falla) return <div role="img" aria-label={alt} className="grid size-full place-items-center bg-lbg/[0.06]"><Icono className="size-20 text-lgold-deep/40" aria-hidden="true" strokeWidth={1.1} /></div>
  return <img ref={img} src={src} alt={alt} loading="lazy" width={900} height={600} onError={() => setFalla(true)} style={{ objectPosition: posicion }} className="size-full object-cover" />
}

export function ParaQuien() {
  return (
    <section id="para-quien" className="landing-papel relative py-24 md:py-32">
      <div className="mx-auto max-w-7xl px-5 lg:px-8">
        <Encabezado papel titulo={['Hecho para', <Acento key="a" papel>cada mesa.</Acento>]} />
        <ul className="mt-14 divide-y divide-lbg/15 border-y border-lbg/15 md:mt-20">
          {filas.map(({ id, titulo, texto, datos, cta, accion, foto, alt, posicion, Icono }, i) => (
            <li key={id} className="py-10 md:py-14">
              <Reveal className={`grid items-center gap-8 md:grid-cols-2 md:gap-14 ${i % 2 ? 'md:[&>*:first-child]:order-2' : ''}`}>
                <div className="aspect-[3/2] overflow-hidden rounded-2xl bg-lbg/[0.06]"><Foto src={foto} alt={alt} posicion={posicion} Icono={Icono} /></div>
                <div>
                  <h3 className="font-serif-display text-5xl text-lbg md:text-6xl">{titulo}</h3>
                  <p className="mt-4 max-w-md text-lg leading-8 text-lbg/75">{texto}</p>
                  <ul className="mt-6 flex flex-col gap-2">
                    {datos.map((d) => <li key={d} className="font-mono-dato flex items-center gap-3 text-sm text-lbg"><span aria-hidden="true" className="h-px w-5 bg-lgold-deep" />{d}</li>)}
                  </ul>
                  <button type="button" onClick={accion} className={`${botonTinta} mt-8`}>{cta} <ArrowRight className="size-4" aria-hidden="true" /></button>
                </div>
              </Reveal>
            </li>
          ))}
        </ul>
      </div>
    </section>
  )
}
