# 01 · Arquitectura con el Modelo C4

Cuatro niveles jerárquicos, de lo general a lo particular: **Contexto → Contenedores → Componentes → Despliegue** (diagramados con `flowchart` estructurado y paleta semántica de alto contraste para visualización limpia tanto en modo claro como oscuro de GitHub).

## Nivel 1 · Contexto del Sistema

Quién utiliza **EasyLunch** y con qué plataformas externas interactúa.

```mermaid
flowchart TB
    classDef actor fill:#FEF3C7,stroke:#D97706,stroke-width:2px,color:#78350F
    classDef core fill:#FFF7ED,stroke:#EA580C,stroke-width:2.5px,color:#7C2D12
    classDef external fill:#F5F3FF,stroke:#7C3AED,stroke-width:2px,color:#4C1D95

    subgraph Actores["👥 Usuarios y Portales"]
        ADM["Administrador / Soporte (Opera cortes, rutas, facturas, reembolsos y tickets)"]:::actor
        EMP["RR. HH. de Empresa (Gestiona empleados, consumo mensual y facturas)"]:::actor
        EMPL["Empleado (Elige platillo diario antes de la hora de corte)"]:::actor
        COM["Comedor Proveedor (Publica platillos, porciones y atiende producción)"]:::actor
        CLI["Cliente Individual (Compra paquetes de 1, 2 o 6 días desde la app)"]:::actor
        REP["Repartidor (Recorre rutas en mapa y confirma entregas con foto)"]:::actor
    end

    EL["🍱 Plataforma EasyLunch (Alimentación programada B2B para empresas y B2C para clientes individuales)"]:::core

    subgraph Externos["🔌 Servicios Externos"]
        STR["Stripe API (PaymentIntents, reembolsos y webhooks firmados)"]:::external
        MAP["Mapbox (Mapas interactivos, polígonos de cobertura y rutas)"]:::external
        SMTP["Servidor SMTP (Invitaciones cifradas y recuperación de contraseña)"]:::external
    end

    ADM -->|"Administra (Panel Web)"| EL
    EMP -->|"Gestiona nómina y facturas (Portal Empresa)"| EL
    EMPL -->|"Elige menú (Portal Empleado / App)"| EL
    COM -->|"Publica menú y producción (Portal Comedor)"| EL
    CLI -->|"Contrata y paga paquetes (App Móvil)"| EL
    REP -->|"Opera paradas con evidencia (App Móvil)"| EL

    EL -->|"Crea PaymentIntent y reembolsa (HTTPS)"| STR
    STR -->|"Notifica cobros y reembolsos (Webhook firmado)"| EL
    EL -->|"Renderiza mapas y rutas (HTTPS)"| MAP
    EL -->|"Despacha correos en cola (SMTP)"| SMTP
```

## Nivel 2 · Contenedores

Piezas desplegables y bases de datos que integran el ecosistema Web, Móvil y Backend.

```mermaid
flowchart TB
    classDef actor fill:#FEF3C7,stroke:#D97706,stroke-width:2px,color:#78350F
    classDef client fill:#ECFDF5,stroke:#059669,stroke-width:2px,color:#064E3B
    classDef backend fill:#EFF6FF,stroke:#2563EB,stroke-width:2px,color:#1E3A8A
    classDef data fill:#EEF2FF,stroke:#4F46E5,stroke-width:2px,color:#1E1B4B
    classDef external fill:#F5F3FF,stroke:#7C3AED,stroke-width:2px,color:#4C1D95

    subgraph Usuarios["👥 Usuarios por Canal"]
        W_USR["Admin, Soporte, RR. HH., Comedor y Empleado (Navegador)"]:::actor
        M_USR["Cliente Individual, Empleado y Repartidor (Android)"]:::actor
    end

    subgraph Clientes["💻 Aplicaciones Cliente"]
        FRONT["Front Web (Next.js 16 + React 19 + Tailwind 4 en Vercel)"]:::client
        MOVIL["App Móvil Android (Kotlin + Jetpack Compose + Retrofit)"]:::client
    end

    subgraph DO["☁️ Backend EasyLunch (DigitalOcean + Docker Compose)"]
        PROXY["Proxy HTTPS (Caddy + Nginx 1.27 - Termina TLS y reenvía)"]:::backend
        API["API REST v1 (Laravel 13 + PHP-FPM 8.3 + Sanctum)"]:::backend
        SCHED["Scheduler (artisan schedule:work - Cortes, vencimientos y avisos)"]:::backend
        WORK["Queue Worker (artisan queue:work - Correos con 3 reintentos)"]:::backend
        DB[("PostgreSQL 17 + PostGIS 3.5 (CHECK, triggers e índices espaciales)")]:::data
        VOL[("Almacenamiento Docker (Fotos de platillos, adjuntos y evidencias)")]:::data
    end

    STR["Stripe (SDK Móvil + API + Webhooks)"]:::external
    MAP["Mapbox API (Mapas en Web y Android)"]:::external
    SMTP["Servidor SMTP"]:::external

    W_USR -->|"HTTPS"| FRONT
    M_USR -->|"App Nativa"| MOVIL
    FRONT -->|"REST JSON + Bearer"| PROXY
    MOVIL -->|"REST JSON + Bearer"| PROXY
    FRONT -.->|"Mapas"| MAP
    MOVIL -.->|"Mapas"| MAP
    MOVIL -.->|"Confirma tarjeta (Stripe SDK)"| STR

    PROXY -->|"FastCGI"| API
    API -->|"SQL y consultas PostGIS"| DB
    API -->|"Guarda imágenes y evidencias"| VOL
    SCHED -->|"Ejecuta cortes y limpiezas"| DB
    API -->|"Encola trabajos (tabla jobs)"| DB
    WORK -->|"Consume jobs"| DB
    WORK -->|"Envía correos"| SMTP
    API -->|"PaymentIntents y Refunds"| STR
    STR -->|"POST /api/v1/webhooks/stripe"| PROXY
```

## Nivel 3 · Componentes Internos de la API (`easyfood/app`)

Arquitectura interna de controlador delgado + capa de servicios de negocio.

```mermaid
flowchart TB
    classDef client fill:#ECFDF5,stroke:#059669,stroke-width:2px,color:#064E3B
    classDef comp fill:#EFF6FF,stroke:#2563EB,stroke-width:2px,color:#1E3A8A
    classDef data fill:#EEF2FF,stroke:#4F46E5,stroke-width:2px,color:#1E1B4B
    classDef external fill:#F5F3FF,stroke:#7C3AED,stroke-width:2px,color:#4C1D95

    CLI["Front Web (Next.js) y App Móvil (Kotlin)"]:::client

    subgraph API_V1["⚙️ API REST v1 (Laravel 13)"]
        RUT["routes/v1.php y routes/api.php (Rutas segmentadas por los 7 roles)"]:::comp
        MW["Middlewares (auth:sanctum, CheckRole, SoloLecturaEnDemo, ProtegerCuentasDeDemo, throttle)"]:::comp
        CTRL["Controladores API V1 (Admin, Empresa, Comedor, Empleado, Cliente, Repartidor, Webhooks)"]:::comp
        CTX["ContextoDelUsuario (Support/Api - Aísla organización del usuario autenticado)"]:::comp
        SRV["Servicios de Dominio (app/Services - EleccionDePlatillos, EjecutorDelCorte, GeneradorDeRutas, ContratacionDePaquetes, Facturas, Liquidaciones)"]:::comp
        PAG["Módulo de Pagos (PasarelaDePagos interface + PasarelaStripe + PagosDePedidos)"]:::comp
        CMD["Comandos Artisan (app/Console/Commands - Disparados por el Scheduler y utilidades demo)"]:::comp
        BIT["Bitácora de Auditoría (Services/Bitacora - Registro inmutable solo-agregar)"]:::comp
        MOD["Modelos Eloquent (app/Models - Sin borrado físico, estados validados)"]:::comp
    end

    DB[("PostgreSQL 17 + PostGIS")]:::data
    STR["Stripe API"]:::external

    CLI -->|"HTTP JSON"| RUT
    RUT -->|"Pasa por"| MW
    MW -->|"Autoriza"| CTRL
    CTRL -->|"Resuelve alcance"| CTX
    CTRL -->|"Delega casos de uso"| SRV
    CMD -->|"Invoca en automático"| SRV
    SRV -->|"Persiste"| MOD
    SRV -->|"Audita eventos"| BIT
    SRV -->|"Cobros y reembolsos"| PAG
    PAG -->|"HTTPS"| STR
    MOD -->|"SQL"| DB
```

## Nivel 4 · Despliegue en Producción

Topología real documentada en `easyfood/docker-compose.prod.yml` y `easyfood/DESPLIEGUE.md`.

```mermaid
flowchart LR
    classDef client fill:#ECFDF5,stroke:#059669,stroke-width:2px,color:#064E3B
    classDef infra fill:#EFF6FF,stroke:#2563EB,stroke-width:2px,color:#1E3A8A
    classDef data fill:#EEF2FF,stroke:#4F46E5,stroke-width:2px,color:#1E1B4B

    subgraph Edge["🌐 Clientes Desplegados"]
        VER["Vercel CDN (Front Web Next.js 16)"]:::client
        AND["Dispositivo Android (App Kotlin + Compose)"]:::client
    end

    subgraph Droplet["☁️ Droplet DigitalOcean (Linux - Firewall SSH/HTTP/HTTPS)"]
        CADDY["Caddy Reverse Proxy (Certificados TLS automáticos -> 127.0.0.1:8080)"]:::infra

        subgraph Compose["🐳 Docker Compose (easylunch-prod)"]
            NGX["web: Nginx 1.27 (Puerto local 127.0.0.1:8080)"]:::infra
            FPM["app: PHP-FPM 8.3 (Imagen solo lectura, límite 512 MB)"]:::infra
            SCH["scheduler: schedule:work (Tareas automáticas, 256 MB)"]:::infra
            WRK["worker: queue:work (Cola de correos, 384 MB)"]:::infra
        end

        PG[("PostgreSQL 17 + PostGIS en Host (Respaldo pg_dump diario con rotación a 7 días)")]:::data
    end

    VER -->|"HTTPS"| CADDY
    AND -->|"HTTPS"| CADDY
    CADDY -->|"HTTP local"| NGX
    NGX -->|"FastCGI"| FPM
    FPM -->|"host.docker.internal:5432"| PG
    SCH -->|"SQL"| PG
    WRK -->|"SQL"| PG
```
