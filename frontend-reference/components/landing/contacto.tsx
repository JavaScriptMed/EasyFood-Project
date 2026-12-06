'use client'

import { useEffect, useState, type FormEvent } from 'react'
import { Check, CircleAlert } from 'lucide-react'
import { enviarMensajeContacto } from '@/lib/api'
import { Cobertura } from './cobertura'
import { EVENTO_PREFILL } from './menu'
import { Acento, botonContorno, botonOro, Encabezado, Reveal } from './ui'

type Campos = { nombre: string; correo: string; empresa: string; mensaje: string }
type Errores = Partial<Record<keyof Campos, string>>

const vacio: Campos = { nombre: '', correo: '', empresa: '', mensaje: '' }

function validar(c: Campos): Errores {
  const e: Errores = {}
  if (c.nombre.trim().length < 2) e.nombre = 'Escribe tu nombre.'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(c.correo.trim())) e.correo = 'Escribe un correo válido.'
  if (c.mensaje.trim().length < 10) e.mensaje = 'Cuéntanos un poco más (mínimo 10 caracteres).'
  return e
}

const base = 'mt-2 w-full rounded-xl border bg-white/[0.05] px-4 py-3.5 text-base text-lcream placeholder:text-lcream/60 transition-colors focus:border-lgold'

function Campo({ id, etiqueta, error, opcional, children }: { id: string; etiqueta: string; error?: string; opcional?: boolean; children: React.ReactNode }) {
  return (
    <div>
      <label htmlFor={id} className="text-sm font-semibold text-lcream">{etiqueta}{opcional && <span className="ml-2 font-normal text-lcream/60">Opcional</span>}</label>
      {children}
      {error && <p id={`${id}-error`} role="alert" className="mt-1.5 flex items-center gap-1.5 text-sm text-red-300"><CircleAlert className="size-4 shrink-0" aria-hidden="true" />{error}</p>}
    </div>
  )
}

function Formulario() {
  const [campos, setCampos] = useState<Campos>(vacio)
  const [errores, setErrores] = useState<Errores>({})
  const [tocados, setTocados] = useState<Partial<Record<keyof Campos, boolean>>>({})
  const [enviando, setEnviando] = useState(false)
  const [falla, setFalla] = useState('')
  const [enviadoA, setEnviadoA] = useState<string | null>(null)

  // «Arma tu semana» y «Para quién» pueden dejar el mensaje ya escrito.
  useEffect(() => {
    const llenar = (e: Event) => {
      const mensaje = (e as CustomEvent<{ mensaje?: string }>).detail?.mensaje
      if (!mensaje) return
      setEnviadoA(null)
      setCampos((c) => ({ ...c, mensaje }))
    }
    window.addEventListener(EVENTO_PREFILL, llenar)
    return () => window.removeEventListener(EVENTO_PREFILL, llenar)
  }, [])

  const cambiar = (k: keyof Campos, v: string) => {
    const siguiente = { ...campos, [k]: v }
    setCampos(siguiente)
    if (tocados[k]) setErrores(validar(siguiente))
  }
  const salir = (k: keyof Campos) => { setTocados((t) => ({ ...t, [k]: true })); setErrores(validar(campos)) }
  const atributos = (k: keyof Campos) => ({ 'aria-invalid': !!errores[k], 'aria-describedby': errores[k] ? `${k}-error` : undefined, className: `${base} ${errores[k] ? 'border-red-300' : 'border-white/15'}` })

  async function enviar(e: FormEvent) {
    e.preventDefault()
    const errs = validar(campos)
    setErrores(errs)
    setTocados({ nombre: true, correo: true, mensaje: true })
    if (Object.keys(errs).length) return
    setFalla('')
    setEnviando(true)
    try {
      await enviarMensajeContacto(campos)
      setEnviadoA(campos.nombre.trim().split(' ')[0])
      setCampos(vacio)
      setTocados({})
    } catch (error) {
      setFalla(error instanceof Error ? error.message : 'No pudimos enviar tu mensaje. Intenta de nuevo.')
    } finally {
      setEnviando(false)
    }
  }

  if (enviadoA) {
    return (
      <div role="status" className="flex h-full min-h-[24rem] flex-col items-start justify-center gap-5 rounded-3xl border border-lgold/40 bg-lgold/[0.07] p-8">
        <span className="grid size-14 place-items-center rounded-full bg-lgold text-lbg"><Check className="size-7" aria-hidden="true" /></span>
        <h3 className="font-serif-display text-4xl text-lcream">Gracias, <Acento>{enviadoA}.</Acento></h3>
        <p className="text-lg leading-7 text-lcream/80">Recibimos tu mensaje. Te respondemos en un día hábil.</p>
        <button onClick={() => setEnviadoA(null)} className={botonContorno}>Enviar otro mensaje</button>
      </div>
    )
  }

  return (
    <form onSubmit={enviar} noValidate className="flex h-full flex-col gap-5 rounded-3xl border border-white/10 bg-lsurface/90 p-6 backdrop-blur-sm sm:p-8">
      <Campo id="nombre" etiqueta="Nombre" error={errores.nombre}><input id="nombre" name="nombre" autoComplete="name" value={campos.nombre} onChange={(e) => cambiar('nombre', e.target.value)} onBlur={() => salir('nombre')} placeholder="ej. Ana López" {...atributos('nombre')} /></Campo>
      <Campo id="correo" etiqueta="Correo" error={errores.correo}><input id="correo" name="correo" type="email" autoComplete="email" value={campos.correo} onChange={(e) => cambiar('correo', e.target.value)} onBlur={() => salir('correo')} placeholder="ej. ana@tuempresa.mx" {...atributos('correo')} /></Campo>
      <Campo id="empresa" etiqueta="Empresa" opcional><input id="empresa" name="empresa" autoComplete="organization" value={campos.empresa} onChange={(e) => cambiar('empresa', e.target.value)} placeholder="ej. Grupo Industrial del Bajío" className={`${base} border-white/15`} /></Campo>
      <Campo id="mensaje" etiqueta="Mensaje" error={errores.mensaje}><textarea id="mensaje" name="mensaje" rows={5} value={campos.mensaje} onChange={(e) => cambiar('mensaje', e.target.value)} onBlur={() => salir('mensaje')} placeholder="ej. Somos 40 personas en Zapopan y queremos empezar el próximo lunes." {...atributos('mensaje')} /></Campo>
      {falla && <p role="alert" className="flex items-start gap-2 rounded-xl border border-red-300/40 bg-red-400/10 px-4 py-3 text-sm text-red-200"><CircleAlert className="mt-0.5 size-4 shrink-0" aria-hidden="true" />{falla}</p>}
      <button type="submit" disabled={enviando} className={`${botonOro} self-start px-9 disabled:cursor-wait disabled:opacity-70`}>{enviando ? 'Enviando…' : 'Enviar mensaje'}</button>
    </form>
  )
}

export function Contacto() {
  return (
    <section id="contacto" className="relative mx-auto max-w-7xl px-5 py-24 md:py-32 lg:px-8">
      <Encabezado titulo={['Hablemos de', <Acento key="a">tu comida.</Acento>]} entrada="Te respondemos en un día hábil. Si ya armaste tu semana, el mensaje viene escrito." />
      {/* El formulario y las zonas van lado a lado, con el mismo alto. Los datos de contacto están en el botón flotante. */}
      <div className="mt-12 grid gap-6 lg:grid-cols-2 lg:gap-8">
        <Reveal className="h-full"><Formulario /></Reveal>
        <Reveal delay={0.12} className="h-full"><Cobertura /></Reveal>
      </div>
    </section>
  )
}
