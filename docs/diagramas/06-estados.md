# 06 · Diagramas de Estados (UML)

Máquinas de estado definidas por las restricciones `CHECK` de PostgreSQL en `easyfood/database/migrations`.

## 6.1 Pedido de Cliente Individual (`pedidos.estado`)

```mermaid
stateDiagram-v2
    [*] --> pendiente_pago : Cliente confirma carrito
    pendiente_pago --> recibido : Webhook payment_intent.succeeded
    pendiente_pago --> cancelado : Expira plazo viernes 18:00
    recibido --> completado : Repartidor confirma entrega
    activo --> completado : Repartidor confirma entrega
    recibido --> cancelado : Reembolso completo aplicado
    activo --> cancelado : Reembolso completo aplicado
    completado --> [*]
    cancelado --> [*]
```

## 6.2 Día de Entrega Individual (`pedido_dias.estado`)

```mermaid
stateDiagram-v2
    [*] --> programada
    programada --> en_ruta : Repartidor inicia ruta
    en_ruta --> entregada : Evidencia fotográfica registrada
    en_ruta --> no_localizado : Motivo reportado por repartidor
    programada --> cancelada : Pedido cancelado o reembolsado
    entregada --> [*]
    no_localizado --> [*]
    cancelada --> [*]
```

## 6.3 Entrega Corporativa a Empresa (`entregas_empresa.estado`)

```mermaid
stateDiagram-v2
    [*] --> programada
    programada --> en_consolidacion : Ejecución de corte diario
    en_consolidacion --> en_ruta : Ruta iniciada por repartidor
    en_ruta --> entregada : Confirmada con evidencia
    en_ruta --> no_localizado : Incidencia en recepción
    no_localizado --> reprogramada : Admin reprograma entrega
    programada --> cancelada : Día sin servicio en empresa
    entregada --> [*]
    reprogramada --> [*]
    cancelada --> [*]
```

## 6.4 Ruta (`rutas.estado`) y Parada (`paradas.estado`)

```mermaid
stateDiagram-v2
    state "Ruta" as R {
        [*] --> borrador : Generada por corte
        borrador --> aprobada : Aprobada por Admin
        aprobada --> en_curso : Primera parada en camino
        en_curso --> completada : Última parada cerrada
        completada --> [*]
    }
    state "Parada" as P {
        [*] --> pendiente
        pendiente --> en_camino : Repartidor inicia traslado
        en_camino --> entregado : Entrega con foto
        en_camino --> no_localizado : No entregada con motivo
        entregado --> [*]
        no_localizado --> [*]
    }
```

## 6.5 Disponibilidad de Repartidor (`repartidores.estado`)

```mermaid
stateDiagram-v2
    [*] --> libre
    libre --> asignado : Ruta asignada
    asignado --> en_ruta : Inicia primera parada
    en_ruta --> libre : Finaliza ruta completa
    libre --> no_disponible : Cambia a fuera de línea
    no_disponible --> libre : Cambia a en línea
    asignado --> libre : Ruta reasignada a otro conductor
```

## 6.6 Revisión Editorial de Platillo (`menus.estado_revision`)

```mermaid
stateDiagram-v2
    [*] --> borrador
    borrador --> en_revision : Enviado por comedor
    en_revision --> publicado : Aprobado por Admin
    en_revision --> rechazado : Rechazado con motivo
    rechazado --> en_revision : Corregido por comedor
    publicado --> en_revision : Modificación de precio, foto o datos
```

## 6.7 Corte Diario (`cortes.estado`) y Orden de Producción

```mermaid
stateDiagram-v2
    state "Corte" as C {
        [*] --> ejecutando
        ejecutando --> correcto
        ejecutando --> con_advertencias
        ejecutando --> fallido : Rollback transaccional
        fallido --> ejecutando : Reintento automático o manual
    }
    state "OrdenProduccion" as O {
        [*] --> pendiente
        pendiente --> lista : Comedor termina preparación
        lista --> pendiente : Corte individual agrega porciones
    }
```

## 6.8 Incidencia, Factura Mensual, Liquidación y Ticket

```mermaid
stateDiagram-v2
    state "Incidencia" as I {
        [*] --> abierta
        abierta --> reasignada : Reasignación de repartidor
        abierta --> resuelta : Cierre directo
        reasignada --> resuelta
    }
    state "FacturaMensual" as F {
        [*] --> borrador
        borrador --> emitida
        emitida --> pagada
    }
    state "LiquidacionComedor" as L {
        [*] --> pendiente
        pendiente --> pagado
    }
    state "TicketSoporte" as T {
        [*] --> abierto
        abierto --> en_proceso
        en_proceso --> resuelto
        resuelto --> cerrado
    }
```
