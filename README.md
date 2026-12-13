<div align="center">

# 🍱 EasyLunch

### Plataforma Integral de Alimentación Programada Corporativa (B2B) e Individual (B2C)

*Conectando empresas, comedores proveedores, clientes individuales y repartidores con cortes automáticos, logística geoespacial en PostGIS y pagos idempotentes con Stripe.*

<p>
  <img src="https://img.shields.io/badge/Laravel_13-FF2D20?style=for-the-badge&logo=laravel&logoColor=white" alt="Laravel 13" />
  <img src="https://img.shields.io/badge/PHP_8.3-777BB4?style=for-the-badge&logo=php&logoColor=white" alt="PHP 8.3" />
  <img src="https://img.shields.io/badge/PostgreSQL_17_+_PostGIS-336791?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL 17 + PostGIS" />
  <img src="https://img.shields.io/badge/Next.js_16-000000?style=for-the-badge&logo=next.js&logoColor=white" alt="Next.js 16" />
  <img src="https://img.shields.io/badge/React_19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React 19" />
  <img src="https://img.shields.io/badge/Kotlin_Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Jetpack Compose" />
  <img src="https://img.shields.io/badge/Stripe-635BFF?style=for-the-badge&logo=stripe&logoColor=white" alt="Stripe" />
  <img src="https://img.shields.io/badge/Mapbox-000000?style=for-the-badge&logo=mapbox&logoColor=white" alt="Mapbox" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
</p>

<p>
  <a href="#-arquitectura-visual-del-sistema-modelo-c4"><strong>Arquitectura C4</strong></a> ·
  <a href="#-atlas-completo-de-diagramas-8-vistas-uml--c4--erd"><strong>8 Vistas UML & ERD</strong></a> ·
  <a href="#-portales-y-roles-del-ecosistema"><strong>7 Roles y Portales</strong></a> ·
  <a href="#-flujos-críticos-del-negocio"><strong>Flujos de Secuencia</strong></a> ·
  <a href="#-inicio-rápido-con-docker"><strong>Inicio Rápido</strong></a>
</p>

</div>

---

## 🎯 ¿Qué es y qué resuelve EasyLunch?

**EasyLunch** automatiza de extremo a extremo la operación diaria de alimentación programada en dos frentes sincronizados:

* **🏢 Canal Corporativo (B2B):** Las empresas firman contratos con porcentaje de subsidio y compra mínima garantizada; sus empleados eligen su menú diario antes del corte (`18:00`) y a fin de mes RR. HH. recibe su facturación consolidada con precios y subsidios congelados.
* **🛍️ Canal Individual (B2C):** Clientes particulares contratan paquetes de **1, 2 o 6 días** desde la app Android en **Kotlin**, validan su domicilio dentro de polígonos **PostGIS** y pagan con tarjeta mediante **Stripe**.
* **🍳 Producción y Última Milla:** Un **corte diario automático** cierra elecciones, genera órdenes exactas para cada **comedor proveedor** y calcula rutas óptimas por zona y capacidad vehicular para que los **repartidores** entreguen con **fotografía de evidencia**.

---

## 📦 Estructura del Monorepo

| Módulo | Rol en el Ecosistema | Stack y Documentación Específica |
| :--- | :--- | :--- |
| 📂 [`easyfood/`](./easyfood/) | **Backend & API REST v1** | Laravel 13, PHP 8.3, Sanctum, PostgreSQL 17 + PostGIS 3.5, Scheduler, Queue Worker, Stripe. Ver [`easyfood/README.md`](./easyfood/README.md) y [`easyfood/DESPLIEGUE.md`](./easyfood/DESPLIEGUE.md). |
| 🌐 [`frontend-reference/`](./frontend-reference/) | **Landing + 4 Portales Web (PWA)** | Next.js 16, React 19, Tailwind CSS v4, Mapbox GL, modo interactivo *«Probar como…»* por rol, desplegado en **Vercel**. |
| 📱 [`movil-easyfood/`](./movil-easyfood/) | **App Móvil Nativa Android** | Kotlin, Jetpack Compose, Retrofit, Stripe Android SDK, Mapbox y cámara de evidencia para Cliente, Empleado y Repartidor. |
| 📐 [`docs/diagramas/`](./docs/diagramas/) | **Atlas de Ingeniería (8 Vistas)** | Documentación visual completa en Mermaid nativo: C4 (4 niveles), Casos de Uso, Clases, Secuencia, Actividades, Estados, ERD y DFD. |

---

## 🏗️ Arquitectura Visual del Sistema (Modelo C4)

```mermaid
flowchart TB
    classDef actor fill:#FEF3C7,stroke:#D97706,stroke-width:2px,color:#78350F
    classDef client fill:#ECFDF5,stroke:#059669,stroke-width:2px,color:#064E3B
    classDef backend fill:#EFF6FF,stroke:#2563EB,stroke-width:2px,color:#1E3A8A
    classDef data fill:#EEF2FF,stroke:#4F46E5,stroke-width:2px,color:#1E1B4B
    classDef external fill:#F5F3FF,stroke:#7C3AED,stroke-width:2px,color:#4C1D95

    subgraph Usuarios["👥 Actores del Ecosistema (7 Roles)"]
        W_USR["Admin · Soporte · RR. HH. Empresa · Comedor · Empleado (Navegador)"]:::actor
        M_USR["Cliente Individual · Empleado · Repartidor (Teléfono Android)"]:::actor
    end

    subgraph Clientes["💻 Aplicaciones Cliente"]
        FRONT["Front Web Multi-Portal (Next.js 16 + React 19 + Tailwind v4 en Vercel)"]:::client
        MOVIL["App Móvil Android (Kotlin + Jetpack Compose + Retrofit)"]:::client
    end

    subgraph DO["☁️ Backend EasyLunch (DigitalOcean + Docker Compose)"]
        PROXY["Proxy HTTPS (Caddy TLS + Nginx 1.27)"]:::backend
        API["API REST v1 (Laravel 13 + PHP-FPM 8.3 + Sanctum RBAC)"]:::backend
        SCHED["Scheduler (schedule:work - Cortes 18:00, vencimientos y precios)"]:::backend
        WORK["Queue Worker (queue:work - Correos cifrados con 3 reintentos)"]:::backend
        DB[("PostgreSQL 17 + PostGIS 3.5 (CHECK, triggers e índices espaciales)")]:::data
        VOL[("Volumen Storage (Fotos de menú, tickets y evidencias)")]:::data
    end

    subgraph Externos["🔌 Servicios Externos"]
        STR["Stripe (PaymentIntents, SDK Móvil y Webhooks firmados)"]:::external
        MAP["Mapbox (Polígonos de cobertura y rutas)"]:::external
        SMTP["Servidor SMTP (Invitaciones y cuentas)"]:::external
    end

    W_USR -->|"HTTPS"| FRONT
    M_USR -->|"App Nativa"| MOVIL
    FRONT -->|"REST JSON + Bearer"| PROXY
    MOVIL -->|"REST JSON / Multipart + Bearer"| PROXY
    FRONT -.->|"Mapas interactivos"| MAP
    MOVIL -.->|"Rutas y cobertura"| MAP
    MOVIL -.->|"Confirmación tarjeta"| STR

    PROXY -->|"FastCGI"| API
    API -->|"SQL + Consultas PostGIS"| DB
    API -->|"Archivos validados"| VOL
    SCHED -->|"Cortes automáticos"| DB
    API -->|"Encola en tabla jobs"| DB
    WORK -->|"Consume cola"| DB
    WORK -->|"Envía correos"| SMTP
    API -->|"Cobros y reembolsos"| STR
    STR -->|"POST /api/v1/webhooks/stripe"| PROXY
```

---

## 🗺️ Atlas Completo de Diagramas (8 Vistas UML / C4 / ERD)

> [!TIP]
> Haz clic en cualquiera de los documentos de [`docs/diagramas/`](./docs/diagramas/) para explorar todos los diagramas renderizados directamente en GitHub sin herramientas externas.

| # | Vista de Ingeniería | Archivo | Contenido Detallado |
| :-: | :--- | :--- | :--- |
| **01** | **Arquitectura C4 (Niveles 1–4)** | [`01-c4-arquitectura.md`](./docs/diagramas/01-c4-arquitectura.md) | Contexto, Contenedores, Componentes internos de Laravel y Despliegue en DigitalOcean + Vercel. |
| **02** | **Casos de Uso (UML)** | [`02-casos-de-uso.md`](./docs/diagramas/02-casos-de-uso.md) | Permisos y diagramas por actor: Admin, Soporte, RR. HH., Empleado, Comedor, Cliente, Repartidor y Scheduler. |
| **03** | **Diagramas de Clases (UML)** | [`03-clases.md`](./docs/diagramas/03-clases.md) | Modelos de dominio Eloquent y patrón *Controlador Delgado + Servicios* (`app/Services`). |
| **04** | **Diagramas de Secuencia (UML)** | [`04-secuencia.md`](./docs/diagramas/04-secuencia.md) | 8 flujos paso a paso: Login, Elección, Stripe idempotente, Corte 18:00, Reparto, Facturas, Reembolsos e Invitaciones. |
| **05** | **Diagramas de Actividades (UML)** | [`05-actividades.md`](./docs/diagramas/05-actividades.md) | Ciclo diario corporativo, pedido sabatino individual, revisión editorial de platillos y cierre mensual. |
| **06** | **Máquinas de Estado (UML)** | [`06-estados.md`](./docs/diagramas/06-estados.md) | Transiciones exactas validadas con restricciones `CHECK` en PostgreSQL (pedidos, rutas, paradas, cortes, facturas). |
| **07** | **Entidad-Relación (PostGIS)** | [`07-modelo-entidad-relacion.md`](./docs/diagramas/07-modelo-entidad-relacion.md) | Esquema completo de PostgreSQL 17 + PostGIS con columnas, tipos de datos y llaves `PK`/`FK`/`UK`. |
| **08** | **Flujo de Datos (DFD 0 y 1)** | [`08-flujo-de-datos.md`](./docs/diagramas/08-flujo-de-datos.md) | Entradas, salidas, 8 procesos nucleares y 8 almacenes de datos del sistema. |

---

## 👥 Portales y Roles del Ecosistema

| Rol | Identificador | Canal | Responsabilidades Clave |
| :--- | :---: | :---: | :--- |
| **Administrador** | `admin` | Panel Web | Empresas, comedores, contratos, aprobación de menús, cortes, rutas, zonas PostGIS, facturación y liquidaciones. |
| **Soporte** | `support` | Panel Web | Atención de tickets con adjuntos, resolución/reasignación de incidencias de reparto y reembolsos en Stripe. |
| **Empresa (RR. HH.)** | `company` | Portal Empresa | Altas/bajas de empleados por invitación, monitoreo de consumo diario/mensual, KPIs y descarga de facturas. |
| **Empleado** | `employee` | Web + Android | Selección o cambio de platillo antes del corte (`18:00`), confirmación de recibido y calificación de servicio. |
| **Comedor** | `provider` | Portal Comedor | Propuesta de platillos con fotografía, cupo de porciones por día, órdenes de producción y estados de liquidación. |
| **Cliente Individual** | `customer` | App Android | Compra de paquetes (1, 2 o 6 días), validación de cobertura PostGIS, pago con Stripe SDK y soporte. |
| **Repartidor** | `driver` | App Android | Estado en línea, navegación de rutas en Mapbox, confirmación con foto de evidencia o reporte de incidencia. |

---

## 🛡️ Pilares de Seguridad, Concurrencia e Integridad de Datos

* **🔒 Sin borrado físico e inmutabilidad histórica:** Triggers en PostgreSQL bloquean `DELETE` en tablas operativas y financieras. Al elegir platillo o crear un pedido, **el precio y el porcentaje de subsidio se congelan** para que futuros ajustes tarifarios nunca alteren facturas o liquidaciones pasadas.
* **💳 Cobros idempotentes y autoprotegidos:** Cada webhook `Stripe-Signature` se registra en `stripe_eventos` para evitar cobros duplicados; si un pago se acredita después de que el pedido expiró, el sistema ejecuta el **reembolso completo automático**.
* **🗺️ Geoespacial nativo con PostGIS 3.5:** Las direcciones se validan contra polígonos reales (`zonas.poligono`) y el `GeneradorDeRutas` reparte paradas respetando zona y capacidad máxima de entregas/platillos por vehículo.
* **🧱 Producción Fail-Closed y Logs sin Secretos:** El contenedor aborta el arranque si `APP_DEBUG != false` o si `CORS_ALLOWED_ORIGINS` está vacío / contiene `*`. El logger `OcultarSecretos` redacta llaves de Stripe y tokens Bearer; los archivos subidos rechazan SVG y se sirven con `Content-Security-Policy: sandbox` y `nosniff`.
* **🧪 Tres Bases Aisladas + Pruebas de Concurrencia:** Separación estricta entre `easylunch` (desarrollo), `easylunch_demo` (modo lectura *«Probar como…»*) y `easylunch_pruebas` (`PHPUnit` + `ConcurrenciaTest` lanzando procesos paralelos reales).

---

## ⚡ Flujos Críticos del Negocio

### 1. Corte Diario Automático (`18:00`), Órdenes de Producción y Rutas PostGIS

```mermaid
sequenceDiagram
    autonumber
    participant SCH as Scheduler (schedule:work)
    participant CA as CorteAutomatico
    participant EX as EjecutorDelCorte
    participant GR as GeneradorDeRutas
    participant DB as PostgreSQL 17 + PostGIS

    SCH->>CA: easylunch:corte-automatico
    CA->>CA: Verifica hora de corte (18:00) y calendario de servicio
    opt Corresponde ejecutar corte para la siguiente entrega
        CA->>EX: ejecutar(fecha_entrega)
        EX->>DB: BEGIN TRANSACTION
        EX->>DB: 1. Aplica regla a empleados sin elección y cierra elecciones (cerrada_en)
        EX->>DB: 2. Consolida OrdenProduccion por comedor y platillo
        EX->>DB: 3. Agrupa EntregaEmpresa por compañía
        EX->>GR: 4. generar(corte, fecha_entrega)
        GR->>DB: Agrupa paradas por polígono PostGIS y capacidad vehicular
        GR->>DB: Crea Rutas en borrador (o registra Incidencia falta_repartidores)
        EX->>DB: Guarda estado del Corte y COMMIT
    end
```

### 2. Pedido Individual desde Android y Confirmación Idempotente con Stripe

```mermaid
sequenceDiagram
    autonumber
    actor K as Cliente Individual
    participant M as App Móvil Kotlin
    participant API as API Laravel v1
    participant PG as PagosDePedidos
    participant ST as Stripe
    participant DB as PostgreSQL 17 + PostGIS

    K->>M: Selecciona paquete (1, 2 o 6 días), dirección y platillos
    M->>API: POST /api/v1/cliente/pedidos
    API->>DB: Valida cobertura PostGIS, aparta porciones y congela precios
    API-->>M: Pedido pendiente_pago (con vence_pago_en)

    K->>M: Confirma pago con tarjeta
    M->>API: POST /api/v1/cliente/pedidos/{id}/pago
    API->>PG: iniciar(pedido)
    PG->>ST: Crea PaymentIntent (MXN)
    ST-->>M: client_secret -> confirma pago en Stripe Android SDK

    ST->>API: POST /api/v1/webhooks/stripe (firma Stripe-Signature)
    API->>PG: procesarEvento()
    PG->>DB: Verifica unicidad en stripe_eventos
    alt Pedido vigente
        PG->>DB: Cambia estado a recibido y audita en Bitácora
    else Pedido vencido o cancelado
        PG->>ST: Dispara reembolso completo automático
    end
    API-->>ST: 200 OK
```

### 3. Mapa Relacional de Dominio (Resumen ERD)

> Consulta las más de 30 tablas con todas sus columnas, tipos espaciales y llaves en [`docs/diagramas/07-modelo-entidad-relacion.md`](./docs/diagramas/07-modelo-entidad-relacion.md).

```mermaid
erDiagram
    ROLES ||--o{ USERS : asigna
    USERS ||--o| EMPRESAS : contacto_rrhh
    USERS ||--o| EMPLEADOS : cuenta
    USERS ||--o| PROVIDERS : comedor
    USERS ||--o| REPARTIDORES : conductor
    ZONAS ||--o{ ADDRESSES : cubre_postgis
    EMPRESAS ||--o{ CONTRATOS_EMPRESA : firma
    EMPRESAS ||--o{ EMPLEADOS : integra
    EMPRESAS ||--o{ FACTURAS_MENSUALES : factura
    PROVIDERS ||--o{ CONTRATOS_COMEDOR : pacta
    PROVIDERS ||--o{ MENUS : cocina
    PROVIDERS ||--o{ LIQUIDACIONES_COMEDOR : liquida
    MENUS ||--o{ DISPONIBILIDAD_DIA : cupo_diario
    EMPLEADOS ||--o{ ELECCIONES_EMPLEADO : elige_congelado
    MENUS ||--o{ ELECCIONES_EMPLEADO : platillo
    CORTES ||--o{ ORDENES_PRODUCCION : consolida
    CORTES ||--o{ ENTREGAS_EMPRESA : agrupa
    CORTES ||--o{ RUTAS : planifica
    REPARTIDORES ||--o{ RUTAS : conduce
    RUTAS ||--o{ PARADAS : ordena
    PAQUETES ||--o{ PEDIDOS : plan_1_2_6_dias
    USERS ||--o{ PEDIDOS : cliente_compra
    PEDIDOS ||--o{ PEDIDO_DIAS : entregas
    PEDIDOS ||--o{ STRIPE_EVENTOS : pagos_idempotentes
```

---

## 🚀 Inicio Rápido con Docker

La guía completa del backend, configuración de las 3 bases (`easylunch`, `easylunch_demo`, `easylunch_pruebas`) y respaldos `pg_dump` se encuentra en [`easyfood/README.md`](./easyfood/README.md), y el paso a paso de servidor productivo en [`easyfood/DESPLIEGUE.md`](./easyfood/DESPLIEGUE.md).

```bash
cd easyfood
cp .env.example .env
# Configura DB_PASSWORD en .env

# 1. Levantar contenedores (PHP-FPM 8.3, Nginx 1.27, Scheduler, Queue Worker y PostGIS 17)
docker compose up -d --build
docker compose exec app composer install
docker compose exec app php artisan key:generate
docker compose exec app php artisan migrate

# 2. Comprobar estado de salud de API + PostgreSQL/PostGIS
curl http://localhost:8000/api/v1/salud

# 3. (Opcional) Levantar entorno Demo con datos de ejemplo en puerto 8001
scripts/demo.sh preparar
scripts/demo.sh servir

# 4. Ejecutar suite de pruebas (funcionales, seguridad y concurrencia)
docker compose exec app php artisan test
```
