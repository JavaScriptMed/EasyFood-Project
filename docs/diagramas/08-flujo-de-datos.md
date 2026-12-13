# 08 · Diagramas de Flujo de Datos (DFD)

## Nivel 0 · Diagrama de Contexto

```mermaid
flowchart LR
    EMP["Empresa y Empleados"]
    COM["Comedores Proveedores"]
    CLI["Clientes Individuales"]
    REP["Repartidores"]
    ADM["Administración y Soporte"]
    STR["Pasarela Stripe"]

    SYS(["0 Plataforma EasyLunch"])

    EMP -->|"Altas de personal y elecciones diarias"| SYS
    SYS -->|"Menú semanal, consumo y facturas"| EMP
    COM -->|"Catálogo de platillos y cupo de porciones"| SYS
    SYS -->|"Órdenes de producción y liquidaciones"| COM
    CLI -->|"Pedidos de paquetes, direcciones y pagos"| SYS
    SYS -->|"Cobertura PostGIS, menú y estado de entrega"| CLI
    REP -->|"Disponibilidad y fotos de evidencia"| SYS
    SYS -->|"Rutas optimizadas y paradas del día"| REP
    ADM -->|"Parámetros, aprobaciones y reembolsos"| SYS
    SYS -->|"KPIs financieros, incidencias y bitácora"| ADM
    SYS -->|"PaymentIntents y solicitudes de reembolso"| STR
    STR -->|"Webhooks firmados de confirmación"| SYS
```

## Nivel 1 · Procesos Principales y Almacenes

```mermaid
flowchart TB
    EMP["Empleado / RR. HH."]
    COM["Comedor"]
    CLI["Cliente Individual"]
    REP["Repartidor"]
    ADM["Administración"]
    STR["Stripe"]

    P1(["1. Gestión de Cuentas y Contratos"])
    P2(["2. Catálogo y Cupo de Porciones"])
    P3(["3. Elección Diaria de Platillos"])
    P4(["4. Pedidos Individuales y Cobro"])
    P5(["5. Corte Automático y Producción"])
    P6(["6. Logística de Rutas y Reparto"])
    P7(["7. Facturación y Liquidaciones"])
    P8(["8. Soporte, Tickets y Bitácora"])

    D1[("D1 Usuarios, Empresas y Contratos")]
    D2[("D2 Menús, Precios y Disponibilidad")]
    D3[("D3 Elecciones Congeladas")]
    D4[("D4 Pedidos y Eventos Stripe")]
    D5[("D5 Cortes y Órdenes de Producción")]
    D6[("D6 Rutas, Paradas e Incidencias")]
    D7[("D7 Facturas y Liquidaciones")]
    D8[("D8 Tickets y Auditoría")]

    ADM -->|"Altas, contratos e invitaciones"| P1
    P1 -->|"Persiste cuentas"| D1
    D1 -->|"Contexto y vigencia"| P1

    COM -->|"Propuesta de platillos"| P2
    ADM -->|"Aprobación editorial"| P2
    P2 -->|"Actualiza catálogo"| D2

    EMP -->|"Selección antes de 18:00"| P3
    D2 -->|"Porciones disponibles"| P3
    P3 -->|"Guarda elección y subsidio"| D3

    CLI -->|" Selección de paquete y dirección"| P4
    P4 -->|"PaymentIntent"| STR
    STR -->|"Webhook firmado"| P4
    P4 -->|"Registra pedido y pago"| D4

    D2 & D3 & D4 -->|"Insumos al corte 18:00"| P5
    P5 -->|"Consolida producción"| D5
    P5 -->|"Órdenes del día"| COM

    D1 & D5 -->|"Entregas y zonas PostGIS"| P6
    P6 -->|"Genera rutas y paradas"| D6
    P6 -->|"Hoja de ruta"| REP
    REP -->|"Foto de evidencia o motivo"| P6

    D1 & D3 & D6 -->|"Entregas confirmadas del mes"| P7
    P7 -->|"Emite cierres"| D7
    P7 -->|"Factura mensual"| EMP
    P7 -->|"Liquidación"| COM

    CLI -->|"Solicitud de ayuda"| P8
    P8 -->|"Registra seguimiento"| D8
    P8 -->|"Indicadores y auditoría"| ADM
```
