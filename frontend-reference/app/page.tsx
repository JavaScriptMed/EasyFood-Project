import type { Metadata } from 'next'
import { PantallaDeCarga } from '@/components/pantalla-de-carga'
import { ArmaTuSemana } from '@/components/landing/arma-tu-semana'
import { Cierre } from '@/components/landing/cierre'
import { Comercial } from '@/components/landing/comercial'
import { ComoFunciona } from '@/components/landing/como-funciona'
import { Contacto } from '@/components/landing/contacto'
import { Hero } from '@/components/landing/hero'
import { Movimiento } from '@/components/landing/movimiento'
import { Nav } from '@/components/landing/nav'
import { ParaQuien } from '@/components/landing/para-quien'
import { Pie } from '@/components/landing/pie'
import { Platillos } from '@/components/landing/platillos'
import { RedesFlotante } from '@/components/landing/redes-flotante'
import { TenedorCursor } from '@/components/landing/tenedor-cursor'

export const metadata: Metadata = {
  title: 'EasyLunch · Tu comida de la semana, resuelta',
  description: 'Comedores certificados cocinan y EasyLunch lleva la comida a tu empresa (lunes a sábado) o a tu casa (sábado) en Guadalajara. Pide antes de las 18:00 del día anterior.',
}

export default function Inicio() {
  return (
    <Movimiento>
      <PantallaDeCarga />
      <div className="landing font-body relative isolate min-h-screen overflow-x-clip bg-lbg text-lcream antialiased">
        <div aria-hidden="true" className="landing-patron pointer-events-none fixed inset-0 -z-10" />
        <TenedorCursor />
        <Nav />
        <main id="contenido">
          <Hero />
          <ComoFunciona />
          <ArmaTuSemana />
          <Platillos />
          <Comercial />
          <ParaQuien />
          <Contacto />
          <Cierre />
        </main>
        <Pie />
        <RedesFlotante />
      </div>
    </Movimiento>
  )
}
