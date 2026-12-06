import type { Metadata } from 'next'
import { LoginDePortal } from '@/components/cuenta/login-portal'

export const metadata: Metadata = { title: 'Iniciar sesión · Comedores · EasyLunch' }

export default function Pagina() {
  return <LoginDePortal portal="comedores" />
}
