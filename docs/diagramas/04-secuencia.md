# 04 · Diagramas de Secuencia (UML)

## 4.1 Inicio de Sesión y Autorización Multi-Organización

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant F as Front Web / App Kotlin
    participant API as API Laravel
    participant MW as Middleware Sanctum y CheckRole
    participant DB as PostgreSQL

    U->>F: Ingresa correo y contraseña
    F->>API: POST /api/auth/login
    API->>MW: Verifica throttle (5 intentos/min por cuenta e IP)
    MW-->>API: Permitido
    API->>DB: Consulta usuario activo y valida hash bcrypt
    alt Credenciales válidas y cuenta activa
        API->>DB: Emite token Sanctum con expiración
        API-->>F: 200 OK (token Bearer + rol + portal destino)
        F->>API: GET /api/v1/... (Authorization Bearer)
        API->>MW: Valida token Sanctum y rol del grupo
        MW->>DB: Carga usuario, rol y organización
        alt Rol autorizado
            MW-->>API: Inyecta ContextoDelUsuario (empresa, comedor o empleado)
            API-->>F: 200 OK (datos aislados de su organización)
        else Rol no permitido
            MW-->>F: 403 Forbidden
        end
    else Credenciales inválidas o límite excedido
        API-->>F: 422 / 429 Demasiados intentos
    end
```

## 4.2 Elección de Platillo por Empleado (Antes del Corte)

```mermaid
sequenceDiagram
    autonumber
    actor E as Empleado
    participant F as Portal Empleado / App
    participant C as EleccionController
    participant S as EleccionDePlatillos
    participant CAL as CalendarioDeServicio
    participant DB as PostgreSQL

    E->>F: Selecciona platillo y tiempo de comida
    F->>C: PUT /api/v1/empleado/elecciones
    C->>S: elegir(empleado, fecha, tiempo, menu)
    S->>S: exigirEmpleadoActivo()
    S->>CAL: Verifica día hábil de servicio y corte abierto
    alt Corte ya cerrado o día sin servicio
        CAL-->>S: Cerrado
        S-->>C: ReglaDeNegocioException
        C-->>F: 422 Unprocessable Entity
    else Corte abierto
        S->>DB: BEGIN TRANSACTION
        S->>DB: Libera porción previa si existía cambio
        S->>DB: Reserva porción en disponibilidad_dia
        S->>DB: Guarda elección congelando precio y porcentaje de subsidio
        S->>DB: COMMIT
        S-->>C: EleccionEmpleado actualizada
        C-->>F: 200 OK
    end
```

## 4.3 Pedido de Cliente Individual y Pago Idempotente con Stripe

```mermaid
sequenceDiagram
    autonumber
    actor K as Cliente Individual
    participant M as App Móvil Kotlin
    participant API as API Laravel
    participant P as ContratacionDePaquetes
    participant PG as PagosDePedidos
    participant ST as Stripe
    participant DB as PostgreSQL

    K->>M: Selecciona paquete (1, 2 o 6 días), dirección y platillos
    M->>API: POST /api/v1/cliente/pedidos
    API->>P: pedir(cliente, paquete, direccion, platillos)
    P->>DB: Valida polígono de cobertura PostGIS y aparta porciones
    P->>DB: Crea pedido pendiente_pago con precio congelado y vence_pago_en
    API-->>M: Pedido creado

    K->>M: Inicia pago con tarjeta
    M->>API: POST /api/v1/cliente/pedidos/{id}/pago
    API->>PG: iniciar(pedido)
    PG->>ST: Crea PaymentIntent (MXN)
    ST-->>PG: client_secret
    API-->>M: client_secret
    M->>ST: Confirma cobro con Stripe Android SDK
    ST-->>M: Resultado de confirmación

    ST->>API: POST /api/v1/webhooks/stripe (firma Stripe-Signature)
    API->>PG: procesarEvento(payload, firma)
    PG->>DB: Consulta tabla stripe_eventos por stripe_event_id
    alt Evento ya procesado (idempotencia)
        PG-->>API: Ignora duplicado
    else Pedido vigente y pagable
        PG->>DB: Actualiza pedido a recibido (pagado_en, últimos 4 dígitos)
        PG->>DB: Registra en Bitácora pedido.pagado
    else Pedido ya vencido o cancelado al llegar el cobro
        PG->>ST: Dispara reembolso completo automático
        PG->>DB: Registra en Bitácora pago.reembolsado_automatico
    end
    API-->>ST: 200 OK
```

## 4.4 Corte Diario Automático (18:00)

```mermaid
sequenceDiagram
    autonumber
    participant SCH as Scheduler (cada minuto)
    participant CA as CorteAutomatico
    participant EX as EjecutorDelCorte
    participant GR as GeneradorDeRutas
    participant DB as PostgreSQL + PostGIS

    SCH->>CA: easylunch:corte-automatico
    CA->>CA: Verifica hora de corte (18:00) y día de servicio
    alt Aún no corresponde o corte ya ejecutado
        CA-->>SCH: Sin acción
    else Corresponde ejecutar corte
        CA->>EX: ejecutar(fecha_entrega)
        EX->>DB: BEGIN TRANSACTION
        EX->>DB: 1. Aplica política a empleados sin elección (último, del día o no entregar)
        EX->>DB: 2. Cierra elecciones (cerrada_en)
        EX->>DB: 3. Consolida OrdenProduccion por comedor y platillo
        EX->>DB: 4. Agrupa EntregaEmpresa por compañía
        EX->>GR: 5. generar(corte, fecha_entrega)
        GR->>DB: Agrupa por zona PostGIS respetando capacidad de vehículos
        GR->>DB: Crea Rutas en borrador y Paradas ordenadas
        GR->>DB: Registra Incidencia falta_repartidores si excede flota
        EX->>DB: Persiste Corte (correcto o con_advertencias) y COMMIT
    end
```

## 4.5 Operación de Ruta y Entrega con Evidencia Fotográfica

```mermaid
sequenceDiagram
    autonumber
    actor R as Repartidor
    participant M as App Móvil Kotlin
    participant API as API Laravel
    participant S as EntregasDelRepartidor
    participant DB as PostgreSQL

    R->>M: Activa disponibilidad en línea
    M->>API: PATCH /api/v1/repartidor/disponibilidad
    R->>M: Consulta rutas asignadas del día
    M->>API: GET /api/v1/repartidor/rutas
    API-->>M: Rutas aprobadas con paradas y coordenadas
    R->>M: Inicia siguiente parada
    M->>API: POST /api/v1/repartidor/paradas/{id}/iniciar
    API->>S: iniciar(parada)
    S->>DB: Marca ruta en_curso y repartidor en_ruta
    alt Entrega exitosa en domicilio / empresa
        R->>M: Captura foto de evidencia
        M->>API: POST /api/v1/repartidor/paradas/{id}/entregar (multipart foto)
        API->>S: entregar(parada, foto)
        S->>DB: Marca parada entregado y actualiza entrega/pedido_dia
    else Destinatario no localizado
        M->>API: POST /api/v1/repartidor/paradas/{id}/no-entregada (motivo)
        S->>DB: Marca parada no_localizado y abre Incidencia automática
    end
    opt Última parada de la ruta finalizada
        S->>DB: Cierra ruta completada y libera repartidor
    end
```

## 4.6 Cierre Mensual: Facturación a Empresas y Liquidación a Comedores

```mermaid
sequenceDiagram
    autonumber
    actor A as Administrador
    participant API as API Laravel
    participant GF as GeneradorDeFacturas
    participant GL as GeneradorDeLiquidaciones
    participant DB as PostgreSQL
    actor RH as RR. HH. Empresa

    A->>API: POST /api/v1/admin/facturas/generar (mes)
    API->>GF: generar(empresa, mes)
    GF->>DB: Calcula platillos entregados por precio y subsidio congelados
    GF->>DB: Evalúa diferencia contra compra mínima mensual del contrato
    GF->>DB: Crea FacturaMensual en borrador con folio consecutivo
    A->>API: POST /api/v1/admin/facturas/{id}/emitir
    API->>DB: Cambia estado a emitida
    RH->>API: GET /api/v1/empresa/facturas
    API-->>RH: Detalle y desglose de factura
    A->>API: POST /api/v1/admin/facturas/{id}/pagar
    API->>DB: Cambia estado a pagada

    A->>API: POST /api/v1/admin/liquidaciones/generar (mes)
    API->>GL: generar(comedor, mes)
    GL->>DB: Suma entregas corporativas + individuales y mínimo garantizado
    A->>API: POST /api/v1/admin/liquidaciones/{id}/pagar
    API->>DB: Marca liquidación pagada
```

## 4.7 Reembolso Administrativo o de Soporte

```mermaid
sequenceDiagram
    autonumber
    actor A as Admin o Soporte
    participant API as API Laravel
    participant RB as ReembolsosDePedidos
    participant ST as Stripe
    participant DB as PostgreSQL

    A->>API: POST /api/v1/admin/pedidos/{id}/reembolso
    API->>RB: reembolsar(pedido)
    RB->>DB: Verifica que el pedido esté recibido/activo y sin reembolso previo
    alt No elegible para reembolso
        API-->>A: 422 Pedido no reembolsable
    else Elegible
        RB->>ST: Solicita Refund por el saldo cobrado
        alt Error en pasarela Stripe
            API-->>A: 502 Error de pasarela (estado local intacto)
        else Reembolso confirmado
            RB->>DB: Marca pedido cancelado con datos de reembolso y Bitácora
            API-->>A: 200 OK
            ST->>API: Webhook charge.refunded
            API->>DB: Convergencia idempotente sin duplicar cambios
        end
    end
```

## 4.8 Alta de Organizaciones y Usuarios por Invitación en Cola

```mermaid
sequenceDiagram
    autonumber
    actor A as Administrador
    participant API as API Laravel
    participant AC as AltaDeCuentas
    participant DB as PostgreSQL
    participant W as Queue Worker
    actor N as Nuevo Usuario

    A->>API: POST /api/v1/admin/empresas (o comedores / repartidores)
    API->>AC: alta(datos)
    AC->>DB: Crea usuario inactivo, organización, contrato e invitación con token
    AC->>DB: Encola trabajo de correo InvitacionDeAcceso en tabla jobs
    W->>DB: Toma trabajo de la cola (hasta 3 intentos con backoff)
    W-->>N: Envía correo con enlace seguro de activación
    N->>API: POST /api/v1/cuentas/invitaciones/{token}/aceptar (nueva contraseña)
    API->>DB: Activa usuario y marca invitación como aceptada
```
