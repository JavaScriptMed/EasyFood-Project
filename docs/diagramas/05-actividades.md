# 05 · Diagramas de Actividades (UML)

## 5.1 Ciclo Diario Corporativo (Del Menú a la Entrega)

```mermaid
flowchart TD
    I(["Inicio"]) --> A["Comedor publica platillos y cupo de porciones"]
    A --> B{"¿Admin aprueba el platillo?"}
    B -->|"No"| B1["Rechazado con motivo"] --> A
    B -->|"Sí"| C["Platillo publicado en menú activo"]
    C --> D["Empleado elige platillo en portal o app"]
    D --> E{"¿Llegó la hora de corte (18:00)?"}
    E -->|"No"| D
    E -->|"Sí"| F["Ejecución de corte automático"]
    F --> G{"¿Empleado sin elección registrada?"}
    G -->|"Sí"| H["Aplica regla configurada (último platillo, platillo del día o sin entrega)"]
    G -->|"No"| I2["Congela y cierra elección"]
    H --> I2
    I2 --> J["Genera órdenes de producción por comedor y platillo"]
    J --> K["Consolida entrega agrupada por empresa"]
    K --> L["Calcula rutas óptimas por zona PostGIS y capacidad vehicular"]
    L --> M{"¿Flota disponible suficiente?"}
    M -->|"No"| M1["Crea incidencia por falta de repartidores"] --> M2["Admin asigna o incorpora repartidor"] --> N
    M -->|"Sí"| N["Ruta creada en estado borrador"]
    N --> O["Admin revisa y aprueba rutas"]
    O --> P["Comedor cocina y marca órdenes como listas"]
    P --> Q["Repartidor inicia ruta y acude a cada parada"]
    Q --> R{"¿Entrega completada?"}
    R -->|"Sí"| S["Sube foto de evidencia y empleado confirma recepción"]
    R -->|"No"| T["Registra motivo de no localizado y abre incidencia"]
    S --> U(["Fin"])
    T --> U
```

## 5.2 Pedido Semanal de Cliente Individual (B2C)

```mermaid
flowchart TD
    I(["Inicio"]) --> A["Cliente elige paquete de 1, 2 o 6 días en App Kotlin"]
    A --> B["Selecciona platillos por día y extras opcionales"]
    B --> C{"¿Dirección dentro de polígono PostGIS?"}
    C -->|"No"| C1["Rechaza pedido por ubicación fuera de cobertura"] --> Z(["Fin"])
    C -->|"Sí"| D["Aparta porciones y congela precios unitarios"]
    D --> E["Crea pedido en pendiente_pago con vencimiento viernes 18:00"]
    E --> F["Cliente paga con tarjeta mediante Stripe SDK"]
    F --> G{"¿Webhook Stripe confirma pago a tiempo?"}
    G -->|"No, vence plazo"| H["Job automático cancela pedido y libera porciones"] --> Z
    G -->|"Sí"| J["Pedido pasa a estado recibido"]
    J --> K["Viernes 18:00 - Corte semanal de clientes individuales"]
    K --> L["Suma porciones confirmadas a órdenes de producción"]
    L --> M["Genera rutas sabatinas de entrega a domicilio"]
    M --> N["Sábado - Repartidor entrega pedido con foto de evidencia"]
    N --> O{"¿Entregado con éxito?"}
    O -->|"Sí"| P["Pedido completado; cliente confirma y califica"] --> Z
    O -->|"No"| Q["Genera incidencia operativa para soporte"] --> Z
```

## 5.3 Flujo Editorial y Revisión de Platillos

```mermaid
flowchart TD
    I(["Inicio"]) --> A["Comedor o Admin registra platillo"]
    A --> B["Platillo ingresa en estado en_revision"]
    B --> C{"Revisión de Administrador"}
    C -->|"Aprueba"| D["Cambia a estado publicado"]
    C -->|"Rechaza"| E["Cambia a estado rechazado con observaciones"]
    E --> F["Comedor corrige información o fotografía"] --> B
    D --> G{"¿Comedor edita precio, foto o descripción?"}
    G -->|"Sí"| B
    G -->|"No"| H["Platillo disponible para elección"]
    H --> I2{"¿Solicita desactivar platillo?"}
    I2 -->|"Sí, sin entregas pendientes"| J["Desactiva disponibilidad (is_available = false)"] --> Z(["Fin"])
    I2 -->|"Sí, con pedidos comprometidos"| K["Bloquea baja por pedidos activos"] --> H
```

## 5.4 Cierre Financiero Mensual (Facturas y Liquidaciones)

```mermaid
flowchart TD
    I(["Inicio de mes"]) --> A["Admin ejecuta cierre financiero del mes anterior"]
    A --> B["Calcula consumo por empresa con precios y subsidios congelados"]
    B --> C{"¿Consumo menor a compra mínima del contrato?"}
    C -->|"Sí"| D["Agrega ajuste por diferencia de compra mínima"]
    C -->|"No"| E["Sin cargo adicional por mínimo"]
    D --> F["Genera FacturaMensual en borrador"]
    E --> F
    F --> G{"¿Validación administrativa correcta?"}
    G -->|"No"| A
    G -->|"Sí"| H["Emite factura para consulta en Portal de Empresa"]
    H --> K["Registra pago de factura"]
    A --> L["Calcula liquidaciones mensuales por comedor"]
    L --> M{"¿Platillos entregados menores al mínimo pactado?"}
    M -->|"Sí"| N["Incluye compensación por mínimo garantizado"]
    M -->|"No"| O["Liquida total de platillos entregados"]
    N --> P["Genera LiquidacionComedor pendiente"]
    O --> P
    P --> Q["Registra pago al comedor"]
    K --> Z(["Fin"])
    Q --> Z
```
