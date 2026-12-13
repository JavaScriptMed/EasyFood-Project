# EasyLunch — Plataforma Integral de Alimentación Programada (B2B + B2C)

![Laravel 13](https://img.shields.io/badge/Laravel-13.x-FF2D20?logo=laravel&logoColor=white)
![PHP 8.3](https://img.shields.io/badge/PHP-8.3-777BB4?logo=php&logoColor=white)
![PostgreSQL 17 + PostGIS](https://img.shields.io/badge/PostgreSQL_17-PostGIS_3.5-336791?logo=postgresql&logoColor=white)
![Next.js 16](https://img.shields.io/badge/Next.js-16-000000?logo=next.js&logoColor=white)
![React 19](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7F52FF?logo=kotlin&logoColor=white)
![Stripe](https://img.shields.io/badge/Stripe-Payments_%26_Webhooks-635BFF?logo=stripe&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-DigitalOcean-2496ED?logo=docker&logoColor=white)

Plataforma multi-portal y móvil para la gestión integral de **comedores corporativos (B2B)** y **paquetes alimenticios individuales (B2C)**. Conecta a **empresas** (que subsidian parcial o totalmente la comida de sus colaboradores), **comedores proveedores** que elaboran los platillos, **clientes individuales** y **repartidores** con rutas geolocalizadas en tiempo real.

---

## Estructura del Monorepo

| Directorio | Componente | Tecnologías Principales |
| :--- | :--- | :--- |
| [`easyfood/`](./easyfood/) | **Backend & API REST v1** | Laravel 13, PHP 8.3, Sanctum, PostgreSQL 17 + PostGIS 3.5, Scheduler, Queue Worker, Stripe, Docker Compose. Ver [`easyfood/README.md`](./easyfood/README.md) y [`easyfood/DESPLIEGUE.md`](./easyfood/DESPLIEGUE.md). |
| [`frontend-reference/`](./frontend-reference/) | **Portales Web (4 Portales + Landing)** | Next.js 16, React 19, Tailwind CSS v4, Mapbox GL, modo interactivo *«Probar como…»* por rol, desplegado en Vercel. |
| [`movil-easyfood/`](./movil-easyfood/) | **Aplicación Móvil Android** | Kotlin, Jetpack Compose, Retrofit, Stripe Android SDK, Mapbox y captura de evidencia fotográfica para Cliente, Empleado y Repartidor. |
| [`docs/diagramas/`](./docs/diagramas/) | **Documentación Visual de Ingeniería** | Las **8 vistas arquitectónicas y UML** completas en Mermaid nativo para GitHub. |

---

## Documentación Visual Completa (`docs/diagramas/`)

| # | Documento | Qué explica | Estándar / Vista |
| :--- | :--- | :--- | :--- |
| **01** | [`01-c4-arquitectura.md`](./docs/diagramas/01-c4-arquitectura.md) | Contexto, Contenedores, Componentes internos de Laravel y Despliegue en DigitalOcean + Vercel | **Modelo C4 (Niveles 1–4)** |
| **02** | [`02-casos-de-uso.md`](./docs/diagramas/02-casos-de-uso.md) | Portales, prefijos de API y casos de uso de los 7 roles + tareas automáticas del Scheduler | **UML Casos de Uso** |
| **03** | [`03-clases.md`](./docs/diagramas/03-clases.md) | Modelos de dominio y capa de servicios (`app/Services`, `PasarelaDePagos`, `Bitacora`) | **UML Clases** |
| **04** | [`04-secuencia.md`](./docs/diagramas/04-secuencia.md) | 8 secuencias: Login, Elección, Stripe idempotente, Corte 18:00, Reparto, Facturas, Reembolsos e Invitaciones | **UML Secuencia** |
| **05** | [`05-actividades.md`](./docs/diagramas/05-actividades.md) | Ciclo diario corporativo, pedido sabatino individual, revisión editorial de platillos y cierre mensual | **UML Actividades** |
| **06** | [`06-estados.md`](./docs/diagramas/06-estados.md) | Máquinas de estado respaldadas por restricciones `CHECK` en PostgreSQL | **UML Estados** |
| **07** | [`07-modelo-entidad-relacion.md`](./docs/diagramas/07-modelo-entidad-relacion.md) | Esquema relacional y espacial completo (PostgreSQL 17 + PostGIS) con columnas y llaves | **ERD Completo** |
| **08** | [`08-flujo-de-datos.md`](./docs/diagramas/08-flujo-de-datos.md) | Flujos de datos externos e internos entre procesos y almacenes | **DFD (Niveles 0 y 1)** |

---

## 1. Arquitectura General del Sistema (Modelo C4 — Contenedores)

```mermaid
flowchart TB
    subgraph Usuarios["Usuarios por Canal (7 Roles)"]
        W_USR["Admin, Soporte, RR. HH. Empresa, Comedor y Empleado (Web)"]
        M_USR["Cliente Individual, Empleado y Repartidor (Android)"]
    end

    subgraph Clientes["Aplicaciones Cliente"]
        FRONT["Front Web (Next.js 16 + React 19 + Tailwind v4 en Vercel)"]
        MOVIL["App Móvil Android (Kotlin + Jetpack Compose + Retrofit)"]
    end

    subgraph DO["Backend EasyLunch (DigitalOcean + Docker Compose)"]
        PROXY["Proxy HTTPS (Caddy + Nginx 1.27)"]
        API["API REST v1 (Laravel 13 + PHP-FPM 8.3 + Sanctum)"]
        SCHED["Scheduler (schedule:work - Cortes 18:00, vencimientos y precios)"]
        WORK["Queue Worker (queue:work - Correos cifrados con 3 reintentos)"]
        DB[("PostgreSQL 17 + PostGIS 3.5 (CHECK, triggers e índices espaciales)")]
        VOL[("Volumen Storage (Fotos de menú, tickets y evidencias)")]
    end

    STR["Stripe (PaymentIntents, SDK Móvil y Webhooks firmados)"]
    MAP["Mapbox (Cobertura y Rutas)"]
    SMTP["Servidor SMTP"]

    W_USR -->|"HTTPS"| FRONT
    M_USR -->|"App Nativa"| MOVIL
    FRONT -->|"JSON + Bearer"| PROXY
    MOVIL -->|"JSON / Multipart + Bearer"| PROXY
    FRONT -.->|"Mapas"| MAP
    MOVIL -.->|"Mapas"| MAP
    MOVIL -.->|"Confirmación de pago"| STR

    PROXY -->|"FastCGI"| API
    API -->|"SQL + PostGIS"| DB
    API -->|"Archivos seguros"| VOL
    SCHED -->|"Cortes automáticos"| DB
    API -->|"Encola en jobs"| DB
    WORK -->|"Procesa cola"| DB
    WORK -->|"SMTP"| SMTP
    API -->|"Cobros y reembolsos"| STR
    STR -->|"Webhook /api/v1/webhooks/stripe"| PROXY
```

---

## 2. Ingeniería de Dominio, Seguridad e Integridad

| Pilar Técnico | Implementación Real en el Sistema |
| :--- | :--- |
| **Aislamiento Multi-Organización y RBAC** | 7 roles (`admin`, `support`, `company`, `employee`, `provider`, `customer`, `driver`) protegidos con `CheckRole` y `ContextoDelUsuario`, garantizando que cada empresa, comedor o empleado solo acceda a su propia organización. |
| **Integridad Declarativa y Sin Borrado Físico** | PostgreSQL 17 aplica `CHECK` de estados, índices únicos parciales y **triggers que bloquean `DELETE`** en tablas críticas. Precios y subsidios se **congelan** al elegir o pedir para que cambios futuros de tarifa no alteren facturas históricas. |
| **Logística Geoespacial con PostGIS** | Validación de direcciones dentro de polígonos de cobertura (`zonas.poligono`), agrupación automática de entregas por zona y armado de rutas según la capacidad de cada vehículo. |
| **Pagos Idempotentes y Reembolso Automático** | Verificación de firma `Stripe-Signature`, registro en `stripe_eventos` contra webhooks duplicados y reembolso automático inmediato si entra el pago de un pedido cuyo plazo ya había vencido. |
| **Seguridad Fail-Closed en Producción** | El contenedor aborta el arranque si `APP_DEBUG != false` o si `CORS_ALLOWED_ORIGINS` está vacío / contiene `*`. `OcultarSecretos` redacta llaves Stripe y tokens en todos los logs; cargas de archivos bloquean SVG y sirven con `CSP: sandbox` y `nosniff`. |
| **Entornos de Base de Datos Aislados y Respaldos** | Separación estricta entre `easylunch` (desarrollo), `easylunch_demo` (modo lectura *«Probar como…»*) y `easylunch_pruebas` (PHPUnit + `ConcurrenciaTest` en paralelo), más `pg_dump` diario comprimido con rotación segura a 7 días. |

---

## 3. Flujos Principales (Secuencia UML)

### 3.1 Corte Diario Automático (18:00), Producción y Generación de Rutas

```mermaid
sequenceDiagram
    autonumber
    participant SCH as Scheduler (schedule:work)
    participant CA as CorteAutomatico
    participant EX as EjecutorDelCorte
    participant GR as GeneradorDeRutas
    participant DB as PostgreSQL + PostGIS

    SCH->>CA: easylunch:corte-automatico
    CA->>CA: Verifica hora de corte (18:00) y calendario de servicio
    opt Corresponde ejecutar corte del día siguiente
        CA->>EX: ejecutar(fecha_entrega)
        EX->>DB: BEGIN TRANSACTION
        EX->>DB: 1. Aplica regla a empleados sin elección y cierra elecciones (cerrada_en)
        EX->>DB: 2. Consolida OrdenProduccion por comedor y platillo
        EX->>DB: 3. Consolida EntregaEmpresa por organización
        EX->>GR: 4. generar(corte, fecha_entrega)
        GR->>DB: Agrupa paradas por zona PostGIS y capacidad vehicular
        GR->>DB: Crea Rutas en borrador (o Incidencia falta_repartidores)
        EX->>DB: Guarda Corte y COMMIT
    end
```

### 3.2 Contratación de Paquete Individual y Webhook Idempotente de Stripe

```mermaid
sequenceDiagram
    autonumber
    actor K as Cliente Individual
    participant M as App Móvil Kotlin
    participant API as API Laravel v1
    participant PG as PagosDePedidos
    participant ST as Stripe
    participant DB as PostgreSQL + PostGIS

    K->>M: Elige paquete (1, 2 o 6 días), dirección y platillos
    M->>API: POST /api/v1/cliente/pedidos
    API->>DB: Valida cobertura PostGIS, aparta porciones y congela precios
    API-->>M: Pedido pendiente_pago (vence_pago_en)

    K->>M: Solicita pagar con tarjeta
    M->>API: POST /api/v1/cliente/pedidos/{id}/pago
    API->>PG: iniciar(pedido)
    PG->>ST: Crea PaymentIntent (MXN)
    ST-->>M: client_secret -> confirma con Stripe Android SDK

    ST->>API: POST /api/v1/webhooks/stripe (Stripe-Signature)
    API->>PG: procesarEvento()
    PG->>DB: Verifica unicidad en stripe_eventos
    alt Pedido vigente
        PG->>DB: Marca pedido recibido y registra Bitácora
    else Pedido vencido o cancelado
        PG->>ST: Ejecuta reembolso completo automático
    end
    API-->>ST: 200 OK
```

---

## 4. Inicio Rápido con Docker

Consulta la documentación detallada del backend en [`easyfood/README.md`](./easyfood/README.md) y la guía de servidor en [`easyfood/DESPLIEGUE.md`](./easyfood/DESPLIEGUE.md).

```bash
cd easyfood
cp .env.example .env
# Define DB_PASSWORD en .env

docker compose up -d --build
docker compose exec app composer install
docker compose exec app php artisan key:generate
docker compose exec app php artisan migrate

# Verificar estado de salud de API + PostGIS
curl http://localhost:8000/api/v1/salud

# Ejecutar suite de pruebas (funcionales, seguridad y concurrencia)
docker compose exec app php artisan test
```
