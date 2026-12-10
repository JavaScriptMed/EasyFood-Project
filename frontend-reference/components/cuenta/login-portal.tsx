'use client'

import Link from 'next/link'
import { useState, type FormEvent } from 'react'
import { ArrowRight, Mail, PlayCircle } from 'lucide-react'
import { entrarADemo, iniciarSesionEnPortal } from '@/lib/auth'
import { DEMO_PUBLICA } from '@/lib/config'
import type { Portal } from '@/lib/types'
import { AuthShell, AvisoAuth, BotonAuth, CampoAuth, CampoContrasena, enlaceSecundario } from './auth-shell'

const textos = {
  admin: { migaja: 'Administración', titulo: 'Bienvenido de vuelta', descripcion: 'Ingresa tus datos para continuar con la operación de hoy.', placeholder: 'ej. nombre@easylunch.mx', boton: 'Entrar al panel', olvide: '/admin/olvide-contrasena' },
  comedores: { migaja: 'Portal de comedores', titulo: 'Entra a tu cocina', descripcion: 'Revisa los pedidos de mañana y organiza tu producción.', placeholder: 'ej. cocina@tucomedor.mx', boton: 'Entrar al portal', olvide: '/comedores/olvide-contrasena' },
  empresas: { migaja: 'Portal de empresas', titulo: 'Entra a tu empresa', descripcion: 'Consulta los pedidos de tu equipo, tu consumo y tus facturas.', placeholder: 'ej. rrhh@tuempresa.mx', boton: 'Entrar al portal', olvide: '/empresas/olvide-contrasena' },
  empleados: { migaja: 'Portal de empleados', titulo: 'Bienvenido a tu comida', descripcion: 'Ingresa con tu correo para elegir tu platillo de mañana.', placeholder: 'ej. nombre@tuempresa.mx', boton: 'Entrar a mi portal', olvide: '/empleados/olvide-contrasena' },
} satisfies Record<Portal, { migaja: string; titulo: string; descripcion: string; placeholder: string; boton: string; olvide: string }>

/** Inicio de sesión de cualquier portal: el mismo formulario, la misma marca; cambia el texto y a dónde lleva. */
export function LoginDePortal({ portal }: { portal: Portal }) {
  const t = textos[portal]
  const [correo, setCorreo] = useState('')
  const [clave, setClave] = useState('')
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function entrar(e: FormEvent) {
    e.preventDefault()
    setError(null)
    setCargando(true)
    const resultado = await iniciarSesionEnPortal(portal, correo, clave)
    if (resultado.estado === 'ok') { window.location.href = resultado.destino; return }
    setCargando(false)
    setError(resultado.mensaje)
  }

  async function probarDemo() {
    setError(null)
    setCargando(true)
    const resultado = await entrarADemo(portal)
    if (resultado.estado === 'ok') { window.location.href = resultado.destino; return }
    setCargando(false)
    setError(resultado.mensaje)
  }

  return (
    <AuthShell volverAlInicio portal={portal} eyebrow={t.migaja} titulo={t.titulo} descripcion={t.descripcion}>
      <form className="flex flex-col gap-5" onSubmit={entrar}>
        <CampoAuth id="correo" label="Correo electrónico" icono={Mail} type="email" name="email" required autoComplete="username" inputMode="email" spellCheck={false} value={correo} onChange={(e) => setCorreo(e.target.value)} placeholder={t.placeholder} />
        <CampoContrasena id="clave" label="Contraseña" name="password" required minLength={6} autoComplete="current-password" value={clave} onChange={(e) => setClave(e.target.value)} placeholder="Tu contraseña" />
        <div className="-mt-2 text-right"><Link href={t.olvide} className={enlaceSecundario}>¿Olvidaste tu contraseña?</Link></div>
        {error && <AvisoAuth>{error}</AvisoAuth>}
        <BotonAuth type="submit" cargando={cargando} textoCargando="Validando acceso…">{t.boton} <ArrowRight aria-hidden="true" /></BotonAuth>
        {DEMO_PUBLICA && (
          <button
            type="button"
            onClick={() => void probarDemo()}
            disabled={cargando}
            className="inline-flex items-center justify-center gap-2 rounded-xl border border-current/20 px-4 py-2.5 text-sm font-semibold opacity-80 outline-none transition-opacity hover:opacity-100 focus-visible:ring-2 focus-visible:ring-lgold disabled:opacity-50"
          >
            <PlayCircle className="size-4" aria-hidden="true" /> Probar este portal sin cuenta (demo)
          </button>
        )}
      </form>
    </AuthShell>
  )
}
