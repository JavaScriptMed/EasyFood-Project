/** Platillos de muestra de la portada (las fotos viven en `public/platillos`). El menú real lo publica cada comedor en la app. */
export const platillos = [
  { id: 'pollo', nombre: 'Pollo teriyaki con arroz', corto: 'Pollo teriyaki', kcal: 520, etiquetas: ['Alto en proteína', 'Sin lácteos'], foto: '/platillos/pollo-teriyaki.webp', encuadre: '50% 50%', descripcion: 'Pollo glaseado con arroz jazmín y verduras salteadas, en plato hondo, vista cenital.' },
  { id: 'bowl', nombre: 'Bowl mexicano', corto: 'Bowl mexicano', kcal: 480, etiquetas: ['Vegetariano', 'Con fibra'], foto: '/platillos/bowl-mexicano.webp', encuadre: '50% 50%', descripcion: 'Arroz, frijoles negros, elote, aguacate y pico de gallo en un bowl.' },
  { id: 'enchiladas', nombre: 'Enchiladas verdes', corto: 'Enchiladas verdes', kcal: 560, etiquetas: ['Tradicional', 'Con pollo'], foto: '/platillos/enchiladas-verdes.webp', encuadre: '42% 50%', descripcion: 'Tres enchiladas bañadas en salsa verde con crema, cebolla y queso.' },
  { id: 'avena', nombre: 'Avena con frutos rojos', corto: 'Avena con frutos', kcal: 290, etiquetas: ['Desayuno', 'Ligero'], foto: '/platillos/avena-frutos-rojos.webp', encuadre: '62% 50%', descripcion: 'Avena cremosa con fresas, zarzamoras y nuez tostada.' },
  { id: 'tacos', nombre: 'Tacos fit', corto: 'Tacos fit', kcal: 410, etiquetas: ['Alto en proteína', 'Bajo en carbohidratos'], foto: '/platillos/tacos-fit.webp', encuadre: '45% 50%', descripcion: 'Tacos de tortilla de nopal con pollo a la plancha y salsa fresca.' },
  { id: 'pozole', nombre: 'Pozole ligero', corto: 'Pozole ligero', kcal: 380, etiquetas: ['Ligero', 'Sin gluten'], foto: '/platillos/pozole-ligero.webp', encuadre: '0% 50%', descripcion: 'Pozole rojo con pollo deshebrado, lechuga, rábano y limón.' },
] as const

export type Platillo = (typeof platillos)[number]

/** Evento que llena el mensaje del formulario de contacto desde otra sección. */
export const EVENTO_PREFILL = 'easylunch:prefill'
/** Evento que cambia el modo de «Arma tu semana» (empresa o persona). */
export const EVENTO_MODO = 'easylunch:modo'

export type Modo = 'empresa' | 'persona'

/** Lleva a la persona al formulario con el mensaje ya escrito y el cursor en el primer campo. */
export function irAContacto(mensaje: string) {
  window.dispatchEvent(new CustomEvent(EVENTO_PREFILL, { detail: { mensaje } }))
  const destino = document.getElementById('contacto')
  destino?.scrollIntoView({ behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth', block: 'start' })
  window.setTimeout(() => document.getElementById('nombre')?.focus({ preventScroll: true }), 500)
}
