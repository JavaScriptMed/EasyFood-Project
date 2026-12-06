'use client'

import { MapPin } from 'lucide-react'
import { listarZonasDisponibles } from '@/lib/api'
import { useAsync } from '@/lib/use-async'

/** Zonas por si el servidor no responde. */
const RESPALDO = ['Guadalajara', 'Zapopan', 'Tlaquepaque', 'Tonalá']

/** «guadalajara» se muestra como «Guadalajara»; un nombre que ya trae mayúsculas no se toca. */
const bonito = (nombre: string) => (nombre === nombre.toLowerCase() ? nombre.replace(/(^|\s)(\S)/g, (_, e, l) => e + l.toUpperCase()) : nombre)

/** Etiquetas sobre la imagen del mapa, en sus coordenadas (524 × 394). Cada una tapa el rótulo que ya trae la captura. */
const ROTULOS = [
  { nombre: 'Zapopan', x: 134, y: 159, ancho: 80 },
  { nombre: 'Guadalajara', x: 236, y: 172, ancho: 112 },
  { nombre: 'Tlaquepaque', x: 215, y: 299, ancho: 112 },
  { nombre: 'Tonalá', x: 384, y: 257, ancho: 92 },
]

const clave = (n: string) => n.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim()

/** El mapa de la zona metropolitana: una imagen fija con sus nombres encima. Las zonas con servicio van en dorado; las demás, atenuadas. */
function Mapa({ activas }: { activas: Set<string> }) {
  const conServicio = ROTULOS.filter((r) => activas.has(clave(r.nombre))).map((r) => r.nombre)
  return (
    <svg viewBox="0 0 524 394" role="img" aria-label={conServicio.length ? `Mapa de la zona metropolitana de Guadalajara. Con servicio: ${conServicio.join(', ')}` : 'Mapa de la zona metropolitana de Guadalajara'} className="absolute inset-0 size-full">
      <image href="/cobertura/mapa-zonas.webp" width="524" height="394" />
      {ROTULOS.map((r) => {
        const activa = activas.has(clave(r.nombre))
        return (
          <g key={r.nombre} transform={`translate(${r.x} ${r.y})`}>
            <rect x={-r.ancho / 2} y="-15" width={r.ancho} height="30" rx="15" fill={activa ? '#e0a813' : '#0b1218'} stroke={activa ? '#e0a813' : 'rgba(250,248,242,0.25)'} strokeWidth="1.2" />
            <text textAnchor="middle" dominantBaseline="central" fontSize="15" fontWeight="600" fill={activa ? '#0e161d' : 'rgba(250,248,242,0.6)'}>{r.nombre}</text>
          </g>
        )
      })}
      <text x="518" y="387" textAnchor="end" fontSize="10" fill="rgba(250,248,242,0.55)">© Mapbox © OpenStreetMap</text>
    </svg>
  )
}

/** Tarjeta «Dónde hay servicio»: el mapa y, debajo, las zonas activas del sistema. */
export function Cobertura() {
  const zonas = useAsync(listarZonasDisponibles)
  const lista = zonas.data ?? []
  // Sin repetidos (el servidor puede mandar «Centro» y «centro»).
  const nombres = [...new Map((lista.length ? lista.map((z) => bonito(z.nombre)) : zonas.loading ? [] : RESPALDO).map((n) => [clave(n), n])).values()]
  const activas = new Set(nombres.map(clave))

  return (
    <section aria-label="Zonas con servicio" className="landing-brillo flex h-full flex-col overflow-hidden rounded-3xl bg-lsurface/90 backdrop-blur-sm">
      {/* En pantallas anchas el mapa ocupa el alto que deje el formulario; el fondo es el de la propia imagen. */}
      <div className="relative aspect-[524/394] bg-[#272727] lg:aspect-auto lg:min-h-[15rem] lg:flex-1">
        <Mapa activas={activas} />
      </div>
      <div className="flex flex-col gap-3 p-6">
        <h3 className="flex items-center gap-2 font-serif-display text-3xl text-lcream"><MapPin className="size-5 text-lgold" aria-hidden="true" /> Dónde entregamos</h3>
        {nombres.length > 0 ? (
          <ul className="flex flex-wrap gap-2">{nombres.map((n) => <li key={n} className="rounded-full bg-lgold px-3 py-1 text-sm font-semibold text-lbg">{n}</li>)}</ul>
        ) : (
          <div aria-hidden="true" className="flex gap-2"><span className="h-7 w-20 animate-pulse rounded-full bg-white/10" /><span className="h-7 w-24 animate-pulse rounded-full bg-white/10" /></div>
        )}
        <p className="text-sm leading-6 text-lcream/65">¿Tu empresa o tu casa está en otra zona? Escríbenos y revisamos cómo llegar.</p>
      </div>
    </section>
  )
}
