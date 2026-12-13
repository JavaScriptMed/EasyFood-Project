# Documentación Visual de Arquitectura — EasyLunch

Colección de las **8 vistas formales de ingeniería de software** escritas en [Mermaid](https://mermaid.js.org/) nativo para GitHub, generadas a partir de las migraciones, modelos, servicios, middlewares, comandos y configuración de despliegue real de **EasyLunch** (`easyfood/`, `frontend-reference/` y `movil-easyfood/`).

> Todos los diagramas utilizan sintaxis Mermaid estable y validada (sin bloques `C4*` experimentales que cruzan flechas sobre contenedores, ni círculos desproporcionados o estereotipos incompatibles).

| # | Documento | Qué documenta | Estándar / Vista |
| :--- | :--- | :--- | :--- |
| **01** | [01-c4-arquitectura.md](./01-c4-arquitectura.md) | Contexto, contenedores (Next.js + Kotlin + DigitalOcean), componentes de la API y despliegue | **Modelo C4 (Niveles 1 a 4)** |
| **02** | [02-casos-de-uso.md](./02-casos-de-uso.md) | Portales, prefijos de API y casos de uso de los 7 roles más el Scheduler automático | **UML Casos de Uso** |
| **03** | [03-clases.md](./03-clases.md) | Modelos de dominio Eloquent y capa de servicios de negocio (`app/Services`) | **UML Clases** |
| **04** | [04-secuencia.md](./04-secuencia.md) | 8 secuencias: Login, Elección, Stripe + Webhooks, Corte 18:00, Reparto, Facturas, Reembolsos e Invitaciones | **UML Secuencia** |
| **05** | [05-actividades.md](./05-actividades.md) | Ciclo diario corporativo, pedido individual sabatino, revisión de platillo y cierre mensual | **UML Actividades** |
| **06** | [06-estados.md](./06-estados.md) | Máquinas de estado basadas en restricciones `CHECK` de PostgreSQL | **UML Estados** |
| **07** | [07-modelo-entidad-relacion.md](./07-modelo-entidad-relacion.md) | Esquema relacional y espacial PostgreSQL 17 + PostGIS con llaves `PK`/`FK`/`UK` | **ERD Completo** |
| **08** | [08-flujo-de-datos.md](./08-flujo-de-datos.md) | Flujos de información externos e internos entre procesos y almacenes | **DFD (Niveles 0 y 1)** |

---

## Resumen Arquitectónico

EasyLunch conecta **empresas** (con subsidio alimenticio para sus empleados), **comedores proveedores** que cocinan los menús y **clientes individuales** que contratan paquetes de 1, 2 o 6 días. Diariamente un **corte automático** cierra elecciones, consolida órdenes de producción y calcula rutas por zonas geográficas (**PostGIS**); los **repartidores** entregan con fotografía de evidencia desde Android y, al cierre de mes, se emiten facturas corporativas y liquidaciones a comedores.
