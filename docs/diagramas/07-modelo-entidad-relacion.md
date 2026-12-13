# 07 · Modelo Entidad-Relación (PostgreSQL 17 + PostGIS 3.5)

Reglas de integridad en base de datos:
* **Sin borrado físico:** Las entidades se desactivan con `activo` / `desactivado_en` y triggers en PostgreSQL bloquean `DELETE` en tablas críticas.
* **Inmutabilidad financiera:** Los precios y porcentajes de subsidio se **congelan** al momento de elegir platillo o confirmar pedido.
* **Validación declarativa:** Estados y rangos protegidos mediante `CHECK`, índices únicos parciales y geometrías espaciales PostGIS.

## 7.1 Cuentas, Organizaciones y Zonas de Cobertura

```mermaid
erDiagram
    roles ||--o{ users : tiene
    users ||--o| user_profiles : perfil
    users ||--o{ addresses : direcciones
    users ||--o| empresas : contacto
    users ||--o| empleados : cuenta
    users ||--o| providers : contacto
    users ||--o| repartidores : cuenta
    users ||--o{ invitaciones : recibe
    users ||--o{ restablecimientos : solicita
    users ||--o{ personal_access_tokens : sesiones
    empresas ||--o{ empleados : tiene
    empresas ||--o{ contratos_empresa : firma
    empresas ||--o{ dias_sin_servicio : cierra
    providers ||--o{ contratos_comedor : firma
    zonas ||--o{ addresses : cubre

    roles {
        bigint id PK
        string name UK
    }
    users {
        bigint id PK
        string name
        string email UK
        string password
        bigint role_id FK
        string phone
        boolean activo
    }
    addresses {
        bigint id PK
        bigint user_id FK
        string label
        text street_address
        decimal latitude
        decimal longitude
        string zona
        boolean is_default
    }
    zonas {
        bigint id PK
        string nombre UK
        geometry poligono
        boolean activo
    }
    empresas {
        bigint id PK
        bigint usuario_id FK
        string nombre UK
        string dominio
        string zona
        string direccion_entrega
        boolean activo
    }
    contratos_empresa {
        bigint id PK
        bigint empresa_id FK
        decimal porcentaje_subsidio
        int compra_minima_mensual
        decimal precio_por_platillo
        date vigencia_inicio
        date vigencia_fin
        time hora_entrega
        time ventana_entrega_inicio
        time ventana_entrega_fin
    }
    empleados {
        bigint id PK
        bigint usuario_id FK
        bigint empresa_id FK
        string departamento
        boolean activo
    }
    providers {
        bigint id PK
        bigint user_id FK
        string nombre UK
        string zona
        boolean activo
    }
    contratos_comedor {
        bigint id PK
        bigint comedor_id FK
        decimal precio_por_platillo
        int compra_minima_mensual
        date vigencia_inicio
        date vigencia_fin
    }
    repartidores {
        bigint id PK
        bigint usuario_id FK
        string numero_empleado UK
        string placas
        string zona_base
        string estado
    }
    invitaciones {
        bigint id PK
        bigint usuario_id FK
        string organizacion_tipo
        string token
    }
    dias_sin_servicio {
        bigint id PK
        bigint empresa_id FK
        date fecha
        string tipo
    }
```

## 7.2 Catálogo, Cortes, Producción y Logística de Rutas

```mermaid
erDiagram
    providers ||--o{ menus : ofrece
    catalog_categories ||--o{ menus : clasifica
    menus ||--o{ precios_de_platillos : historial
    menus ||--o{ disponibilidad_dia : porciones
    empleados ||--o{ elecciones_empleado : elige
    menus ||--o{ elecciones_empleado : elegido
    cortes ||--o{ ordenes_produccion : genera
    cortes ||--o{ entregas_empresa : consolida
    cortes ||--o{ rutas : crea
    providers ||--o{ ordenes_produccion : produce
    menus ||--o{ ordenes_produccion : de
    empresas ||--o{ entregas_empresa : recibe
    repartidores ||--o{ rutas : recorre
    rutas ||--o{ entregas_empresa : agrupa
    rutas ||--o{ paradas : tiene
    entregas_empresa ||--o{ paradas : origina
    rutas ||--o{ incidencias : reporta
    entregas_empresa ||--o{ incidencias : reporta
    repartidores ||--o{ incidencias : reasignada
    entregas_empresa ||--o{ recepciones : confirma

    menus {
        bigint id PK
        bigint provider_id FK
        bigint category_id FK
        string name
        decimal price
        string tiempo_comida
        string estado_revision
        string motivo_rechazo
        boolean is_available
    }
    precios_de_platillos {
        bigint id PK
        bigint menu_id FK
        decimal precio_venta
        decimal costo
        date vigente_desde
        date vigente_hasta
    }
    disponibilidad_dia {
        bigint id PK
        bigint menu_id FK
        date fecha
        int porciones_maximas
        int porciones_tomadas
    }
    elecciones_empleado {
        bigint id PK
        bigint empleado_id FK
        bigint menu_id FK
        date fecha
        string tiempo_comida
        string origen
        decimal precio_congelado
        decimal porcentaje_subsidio_congelado
        timestamptz cerrada_en
    }
    cortes {
        bigint id PK
        date fecha_entrega
        string tipo
        string estado
        bigint ejecutado_por FK
        int elecciones_cerradas
        int rutas_creadas
    }
    ordenes_produccion {
        bigint id PK
        bigint corte_id FK
        bigint comedor_id FK
        bigint menu_id FK
        int porciones_totales
        int porciones_empresas
        int porciones_individuales
        string estado
    }
    entregas_empresa {
        bigint id PK
        bigint corte_id FK
        bigint empresa_id FK
        bigint ruta_id FK
        date fecha
        int platillos
        string estado
        time ventana_inicio
        time ventana_fin
    }
    rutas {
        bigint id PK
        bigint corte_id FK
        bigint repartidor_id FK
        date fecha
        string estado
        int capacidad_entregas
        int capacidad_platillos
        decimal distancia_km
    }
    paradas {
        bigint id PK
        bigint ruta_id FK
        int orden
        bigint entrega_empresa_id FK
        bigint pedido_dia_id FK
        string nombre_destinatario
        string direccion
        time hora_estimada
        string estado
    }
    incidencias {
        bigint id PK
        date fecha
        string tipo
        string prioridad
        string estado
        bigint ruta_id FK
        bigint entrega_empresa_id FK
        bigint repartidor_reasignado_id FK
    }
    recepciones {
        bigint id PK
        bigint usuario_id FK
        bigint entrega_empresa_id FK
        bigint pedido_dia_id FK
        timestamptz confirmada_en
    }
```

## 7.3 Pedidos Individuales, Pasarela Stripe, Soporte y Facturación

```mermaid
erDiagram
    users ||--o{ pedidos : compra
    paquetes ||--o{ pedidos : plan
    addresses ||--o{ pedidos : entrega
    pedidos ||--o{ pedido_dias : entrega
    pedido_dias ||--o{ pedido_dia_platillos : contiene
    menus ||--o{ pedido_dia_platillos : platillo
    pedido_dias ||--o| paradas : se_entrega_en
    pedidos ||--o{ stripe_eventos : pagos
    users ||--o{ tickets : abre
    pedidos ||--o{ tickets : sobre
    tickets ||--o{ mensajes_ticket : mensajes
    empresas ||--o{ facturas_mensuales : factura
    providers ||--o{ liquidaciones_comedor : liquida
    users ||--o{ registros_auditoria : acciones

    paquetes {
        bigint id PK
        string nombre
        int dias "1, 2 o 6"
        decimal descuento_porcentaje
        boolean activo
    }
    pedidos {
        bigint id PK
        string folio UK
        bigint cliente_id FK
        bigint paquete_id FK
        bigint direccion_id FK
        decimal total
        string estado
        string metodo_pago
        char ultimos_digitos
        timestamptz pagado_en
        timestamptz vence_pago_en
        timestamptz reembolsado_en
        decimal monto_reembolsado
        string stripe_refund_id
    }
    pedido_dias {
        bigint id PK
        bigint pedido_id FK
        date fecha
        string estado
        string evidencia_foto_url
        timestamptz entregada_en
    }
    pedido_dia_platillos {
        bigint id PK
        bigint pedido_dia_id FK
        bigint menu_id FK
        string tiempo_comida
        decimal precio_congelado
        boolean es_extra
    }
    stripe_eventos {
        bigint id PK
        string stripe_event_id UK
        string tipo
        bigint pedido_id FK
        string resultado
    }
    tickets {
        bigint id PK
        string folio UK
        bigint cliente_id FK
        bigint pedido_id FK
        string asunto
        string estado
    }
    mensajes_ticket {
        bigint id PK
        bigint ticket_id FK
        bigint autor_id FK
        string autor_tipo
        text texto
    }
    facturas_mensuales {
        bigint id PK
        string folio UK
        bigint empresa_id FK
        date mes
        int platillos
        decimal parte_empresa
        decimal parte_empleados
        decimal diferencia_minimo
        decimal total
        string estado
    }
    liquidaciones_comedor {
        bigint id PK
        bigint comedor_id FK
        date mes
        int platillos_entregados
        int platillos_faltantes
        decimal diferencia_minimo
        decimal monto
        string estado
    }
    registros_auditoria {
        bigint id PK
        bigint usuario_id FK
        string accion
        string entidad
        string entidad_id
        text detalle
    }
```

## 7.4 Tablas Auxiliares y de Sistema

| Tabla | Propósito |
| :--- | :--- |
| `configuracion` | Hora de corte, política sin elección y parámetros operativos globales |
| `contadores_folio` | Secuencias sin huecos para folios de facturas, pedidos y tickets |
| `avisos` | Alertas automáticas de contratos próximos a vencer |
| `costos_operativos` | Costos de reparto, empaque, nómina y tecnología para indicadores financieros |
| `mensajes_contacto` | Captura del formulario público de contacto en portada |
| `calificaciones_platillo` y `calificaciones_entrega` | Reseñas y estrellas otorgadas por empleados y clientes |
| `jobs`, `cache`, `personal_access_tokens` | Cola asíncrona, caché y tokens Bearer de Laravel Sanctum |
