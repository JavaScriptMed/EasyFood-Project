# 03 · Diagramas de Clases (UML)

Clases reales de `easyfood/app/Models` y `easyfood/app/Services`, segmentadas por subdominio para máxima legibilidad.

## 3.1 Cuentas, Organizaciones y Cobertura Espacial

```mermaid
classDiagram
    direction LR
    class Role {
        +bigint id
        +String name
    }
    class User {
        +bigint id
        +String name
        +String email
        +String phone
        +boolean activo
    }
    class UserProfile
    class Address {
        +String street_address
        +Decimal latitude
        +Decimal longitude
        +String zona
        +boolean is_default
    }
    class Zona {
        +String nombre
        +Geometry poligono_postgis
        +boolean activo
    }
    class Empresa {
        +String nombre
        +String dominio
        +String zona
        +String direccion_entrega
        +boolean activo
    }
    class ContratoEmpresa {
        +Decimal porcentaje_subsidio
        +int compra_minima_mensual
        +Decimal precio_por_platillo
        +Date vigencia_inicio
        +Date vigencia_fin
        +Time hora_entrega
        +Time ventana_entrega_inicio
        +Time ventana_entrega_fin
    }
    class Empleado {
        +String departamento
        +boolean activo
    }
    class Provider {
        <<Comedor>>
        +String nombre
        +String zona
        +boolean activo
    }
    class ContratoComedor {
        +Decimal precio_por_platillo
        +int compra_minima_mensual
        +Date vigencia_inicio
        +Date vigencia_fin
    }
    class Repartidor {
        +String numero_empleado
        +String placas
        +String zona_base
        +String estado
    }
    class Invitacion {
        +String token
        +String organizacion_tipo
        +Timestamp expira_en
    }
    class Restablecimiento

    Role "1" --> "*" User
    User "1" --> "0..1" UserProfile
    User "1" --> "*" Address
    User "1" --> "0..1" Empresa : contacto_rrhh
    User "1" --> "0..1" Empleado
    User "1" --> "0..1" Provider
    User "1" --> "0..1" Repartidor
    User "1" --> "*" Invitacion
    User "1" --> "*" Restablecimiento
    Empresa "1" --> "*" ContratoEmpresa
    Empresa "1" --> "*" Empleado
    Provider "1" --> "*" ContratoComedor
    Zona "1" --> "*" Address : ubica_con_postgis
```

## 3.2 Catálogo y Operación Diaria (Cortes, Producción y Rutas)

```mermaid
classDiagram
    direction LR
    class Provider
    class Menu {
        <<Platillo>>
        +String name
        +Decimal price
        +String tiempo_comida
        +String estado_revision
        +String motivo_rechazo
        +boolean is_available
    }
    class CatalogCategory
    class PrecioDePlatillo {
        +Decimal precio_venta
        +Decimal costo
        +Date vigente_desde
        +Date vigente_hasta
    }
    class DisponibilidadDia {
        +Date fecha
        +int porciones_maximas
        +int porciones_tomadas
    }
    class EleccionEmpleado {
        +Date fecha
        +String tiempo_comida
        +String origen
        +Decimal precio_congelado
        +Decimal porcentaje_subsidio_congelado
        +Timestamp cerrada_en
    }
    class Empleado
    class Corte {
        +Date fecha_entrega
        +String tipo
        +String estado
        +int elecciones_cerradas
        +int rutas_creadas
    }
    class OrdenProduccion {
        +int porciones_totales
        +int porciones_empresas
        +int porciones_individuales
        +String estado
    }
    class EntregaEmpresa {
        +Date fecha
        +int platillos
        +String estado
        +Time ventana_inicio
        +Time ventana_fin
    }
    class Ruta {
        +Date fecha
        +String estado
        +int capacidad_entregas
        +int capacidad_platillos
        +Decimal distancia_km
    }
    class Parada {
        +int orden
        +Time hora_estimada
        +String estado
        +String evidencia
    }
    class Repartidor
    class Incidencia {
        +String tipo
        +String prioridad
        +String estado
    }
    class Empresa

    Provider "1" --> "*" Menu
    CatalogCategory "1" --> "*" Menu
    Menu "1" --> "*" PrecioDePlatillo
    Menu "1" --> "*" DisponibilidadDia
    Empleado "1" --> "*" EleccionEmpleado
    Menu "1" --> "*" EleccionEmpleado
    Corte "1" --> "*" OrdenProduccion
    Corte "1" --> "*" EntregaEmpresa
    Corte "1" --> "*" Ruta
    Provider "1" --> "*" OrdenProduccion
    Menu "1" --> "*" OrdenProduccion
    Empresa "1" --> "*" EntregaEmpresa
    Repartidor "1" --> "*" Ruta
    Ruta "1" --> "*" EntregaEmpresa
    Ruta "1" --> "*" Parada
    EntregaEmpresa "1" --> "*" Parada
    Ruta "1" --> "*" Incidencia
    EntregaEmpresa "1" --> "*" Incidencia
```

## 3.3 Pedidos Individuales, Pagos Stripe, Soporte y Facturación

```mermaid
classDiagram
    direction LR
    class User
    class Address
    class Paquete {
        +String nombre
        +int dias_1_2_o_6
        +Decimal descuento_porcentaje
        +boolean activo
    }
    class Pedido {
        +String folio
        +Date fecha_inicio
        +Date fecha_fin
        +Decimal total
        +String estado
        +String metodo_pago
        +String ultimos_digitos
        +Timestamp pagado_en
        +Timestamp vence_pago_en
        +Timestamp reembolsado_en
        +Decimal monto_reembolsado
    }
    class PedidoDia {
        <<EntregaSabado>>
        +Date fecha
        +String estado
        +String evidencia_foto_url
        +Timestamp entregada_en
    }
    class PedidoDiaPlatillo {
        +String tiempo_comida
        +Decimal precio_congelado
        +boolean es_extra
    }
    class Menu
    class Parada
    class Recepcion {
        +Timestamp confirmada_en
    }
    class StripeEvento {
        +String stripe_event_id
        +String tipo
        +String resultado
    }
    class Ticket {
        +String folio
        +String asunto
        +String estado
    }
    class MensajeTicket {
        +String texto
        +String adjunto
        +String autor_tipo
    }
    class FacturaMensual {
        +String folio_consecutivo
        +Date mes
        +Decimal parte_empresa
        +Decimal parte_empleados
        +Decimal diferencia_minimo
        +Decimal total
        +String estado
    }
    class LiquidacionComedor {
        +Date mes
        +int platillos_entregados
        +Decimal diferencia_minimo
        +Decimal monto
        +String estado
    }
    class Empresa
    class Provider
    class RegistroAuditoria {
        +String accion
        +String entidad
        +String detalle
    }

    User "1" --> "*" Pedido : cliente
    Paquete "1" --> "*" Pedido
    Address "1" --> "*" Pedido
    Pedido "1" --> "*" PedidoDia
    PedidoDia "1" --> "*" PedidoDiaPlatillo
    Menu "1" --> "*" PedidoDiaPlatillo
    PedidoDia "1" --> "0..1" Parada
    PedidoDia "1" --> "*" Recepcion
    StripeEvento "*" --> "0..1" Pedido
    User "1" --> "*" Ticket
    Pedido "1" --> "*" Ticket
    Ticket "1" --> "*" MensajeTicket
    Empresa "1" --> "*" FacturaMensual
    Provider "1" --> "*" LiquidacionComedor
    User "1" --> "*" RegistroAuditoria
```

## 3.4 Capa de Servicios (Controlador Delgado + Servicios de Dominio)

```mermaid
classDiagram
    direction TB
    class ApiV1Controller {
        <<ControladoresV1>>
        +validarPeticion()
        +delegarCasoDeUso()
    }
    class PasarelaDePagos {
        <<interface>>
        +crearIntento()
        +reembolsar()
        +verificarFirma()
    }
    class PasarelaStripe
    class PagosDePedidos {
        +iniciar()
        +procesarEvento()
    }
    class ReembolsosDePedidos
    class ContratacionDePaquetes {
        +pedir()
        +confirmarPago()
        +cancelarVencidos()
    }
    class EleccionDePlatillos {
        +elegir()
        +quitar()
    }
    class EjecutorDelCorte {
        +ejecutar()
    }
    class CorteAutomatico {
        +ejecutarSiCorresponde()
    }
    class CorteDeIndividuales {
        +ejecutar()
        +ejecutarSiCorresponde()
    }
    class GeneradorDeRutas {
        +generar()
    }
    class ReasignacionDeRutas
    class MovimientoDeParadas
    class EntregasDelRepartidor {
        +iniciar()
        +entregar()
        +noEntregada()
    }
    class ConfirmacionDeRecepcion
    class GeneradorDeFacturas {
        +generar()
        +emitir()
        +marcarPagada()
    }
    class GeneradorDeLiquidaciones
    class CalendarioDeServicio
    class AltaDeCuentas
    class Invitaciones
    class Bitacora
    class Geocodificador
    class ZonasDeEntrega
    class Folios

    ApiV1Controller ..> PagosDePedidos
    ApiV1Controller ..> ContratacionDePaquetes
    ApiV1Controller ..> EleccionDePlatillos
    ApiV1Controller ..> EntregasDelRepartidor
    ApiV1Controller ..> GeneradorDeFacturas
    ApiV1Controller ..> GeneradorDeLiquidaciones
    ApiV1Controller ..> ReasignacionDeRutas
    ApiV1Controller ..> MovimientoDeParadas
    ApiV1Controller ..> AltaDeCuentas
    PasarelaStripe ..|> PasarelaDePagos
    PagosDePedidos --> PasarelaDePagos
    PagosDePedidos --> ContratacionDePaquetes
    ReembolsosDePedidos --> PasarelaDePagos
    CorteAutomatico --> EjecutorDelCorte
    EjecutorDelCorte --> GeneradorDeRutas
    CorteDeIndividuales --> GeneradorDeRutas
    EjecutorDelCorte --> CalendarioDeServicio
    EleccionDePlatillos --> CalendarioDeServicio
    ContratacionDePaquetes --> CalendarioDeServicio
    GeneradorDeFacturas --> Folios
    AltaDeCuentas --> Invitaciones
    ConfirmacionDeRecepcion --> Bitacora
    EntregasDelRepartidor --> Bitacora
    ContratacionDePaquetes --> ZonasDeEntrega
    ZonasDeEntrega --> Geocodificador
```
