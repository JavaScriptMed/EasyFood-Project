# 02 · Diagramas de Casos de Uso (UML)

Casos de uso diagramados con óvalos tipo estadio `([...])` para una visualización limpia y proporcionada en GitHub.

## Actores, Roles y Portales

| Actor | Rol en Base de Datos | Canal de Acceso | Prefijo API v1 |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin` | Panel Web | `/api/v1/admin` |
| **Soporte** | `support` | Panel Web (clientes, pedidos, tickets, incidencias) | `/api/v1/admin` |
| **RR. HH. de Empresa** | `company` | Portal de Empresas | `/api/v1/empresa` |
| **Empleado** | `employee` | Portal de Empleados / App Móvil | `/api/v1/empleado` |
| **Comedor Proveedor** | `provider` | Portal de Comedores | `/api/v1/comedor` |
| **Cliente Individual** | `customer` | App Móvil Android | `/api/v1/cliente` |
| **Repartidor** | `driver` | App Móvil Android | `/api/v1/repartidor` |

## 2.1 Administrador y Soporte

```mermaid
flowchart LR
    A["Actor: Administrador"]
    S["Actor: Soporte"]
    subgraph SIS_ADM["Sistema EasyLunch - Panel de Administración"]
        direction TB
        U1(["Gestionar empresas y contratos"])
        U2(["Gestionar comedores y contratos"])
        U3(["Revisar y publicar platillos"])
        U4(["Programar vigencia de precios"])
        U5(["Configurar operación y calendario"])
        U6(["Ejecutar corte y vista previa"])
        U7(["Generar, aprobar y reordenar rutas"])
        U8(["Gestionar repartidores"])
        U9(["Resolver y reasignar incidencias"])
        U10(["Emitir facturas mensuales a empresas"])
        U11(["Generar liquidaciones a comedores"])
        U12(["Consultar dashboard e indicadores"])
        U13(["Administrar polígonos y zonas de cobertura"])
        U14(["Gestionar paquetes de 1, 2 y 6 días"])
        U15(["Atender tickets de soporte"])
        U16(["Procesar reembolsos de pedidos"])
        U17(["Auditar bitácora del sistema"])
        U18(["Enviar invitaciones de acceso"])
    end
    A --- U1 & U2 & U3 & U4 & U5 & U6 & U7 & U8 & U10 & U11 & U12 & U13 & U14 & U17 & U18
    A --- U9 & U15 & U16
    S --- U9 & U15 & U16
    U7 -.->|"include"| U6
    U10 -.->|"include"| U12
```

## 2.2 Empresa (RR. HH.) y Empleado

```mermaid
flowchart LR
    R["Actor: RR. HH. de la Empresa"]
    E["Actor: Empleado"]
    subgraph SIS_EMP["Sistema EasyLunch - Portales Corporativos"]
        direction TB
        E1(["Aceptar invitación y definir contraseña"])
        E2(["Consultar menú de la próxima entrega"])
        E3(["Elegir o cambiar platillo diario"])
        E4(["Cancelar elección antes del corte"])
        E5(["Confirmar recepción de comida"])
        E6(["Calificar platillo y entrega"])
        E7(["Consultar historial personal"])
        H1(["Dar de alta e invitar empleados"])
        H2(["Activar o desactivar empleados"])
        H3(["Consultar pedidos programados para mañana"])
        H4(["Revisar consumo acumulado del mes"])
        H5(["Consultar y descargar facturas mensuales"])
        H6(["Revisar indicadores de RR. HH."])
    end
    E --- E1 & E2 & E3 & E4 & E5 & E6 & E7
    R --- H1 & H2 & H3 & H4 & H5 & H6
    E3 -.->|"include"| E2
    E4 -.->|"extend: antes de las 18:00"| E3
    H1 -.->|"include"| E1
```

## 2.3 Comedor Proveedor

```mermaid
flowchart LR
    C["Actor: Comedor"]
    subgraph SIS_COM["Sistema EasyLunch - Portal de Comedores"]
        direction TB
        C1(["Crear y editar platillos"])
        C2(["Subir fotografía del platillo"])
        C3(["Definir porciones disponibles por día"])
        C4(["Consultar órdenes de producción del día"])
        C5(["Marcar órdenes de producción como listas"])
        C6(["Consultar pagos y liquidaciones mensuales"])
        C7(["Consultar perfil del comedor"])
        C8(["Invitar personal del comedor"])
        C9(["Enviar platillo a revisión administrativa"])
    end
    C --- C1 & C2 & C3 & C4 & C5 & C6 & C7 & C8
    C2 -.->|"extend"| C1
    C1 -.->|"include"| C9
```

## 2.4 Cliente Individual (App Móvil)

```mermaid
flowchart LR
    K["Actor: Cliente Individual"]
    ST["Sistema Externo: Stripe"]
    subgraph SIS_CLI["Sistema EasyLunch - App Móvil del Cliente"]
        direction TB
        K1(["Registrarse e iniciar sesión"])
        K2(["Explorar paquetes de 1, 2 y 6 días"])
        K3(["Consultar menú semanal"])
        K4(["Registrar dirección validada con PostGIS"])
        K5(["Armar y confirmar pedido semanal"])
        K6(["Pagar pedido con tarjeta"])
        K7(["Consultar estado de mis pedidos"])
        K8(["Confirmar recepción de entrega"])
        K9(["Calificar entrega y platillos"])
        K10(["Abrir y dar seguimiento a ticket de soporte"])
    end
    K --- K1 & K2 & K3 & K4 & K5 & K6 & K7 & K8 & K9 & K10
    K5 -.->|"include"| K4
    K5 -.->|"include"| K3
    K6 -.->|"include"| K5
    K6 --- ST
    K8 -.->|"extend: pedido entregado"| K7
```

## 2.5 Repartidor (App Móvil)

```mermaid
flowchart LR
    D["Actor: Repartidor"]
    subgraph SIS_REP["Sistema EasyLunch - App Móvil del Repartidor"]
        direction TB
        D1(["Cambiar disponibilidad en línea / fuera de línea"])
        D2(["Consultar rutas asignadas del día"])
        D3(["Iniciar siguiente parada de la ruta"])
        D4(["Confirmar entrega con fotografía de evidencia"])
        D5(["Reportar parada no entregada con motivo"])
        D6(["Visualizar mapa interactivo de la ruta"])
        D7(["Generar incidencia automática para soporte"])
    end
    D --- D1 & D2 & D3 & D4 & D5 & D6
    D3 -.->|"include"| D2
    D4 -.->|"include"| D3
    D5 -.->|"include"| D3
    D5 -.->|"include"| D7
```

## 2.6 Procesos Automáticos (Scheduler)

```mermaid
flowchart LR
    T["Actor: Scheduler Laravel"]
    subgraph SIS_SCH["Sistema EasyLunch - Tareas Programadas"]
        direction TB
        T1(["Ejecutar corte general diario (18:00)"])
        T2(["Ejecutar corte semanal de individuales (viernes)"])
        T3(["Cancelar pedidos con pago vencido"])
        T4(["Emitir avisos de contratos próximos a vencer"])
        T5(["Aplicar precios programados vigentes"])
        T6(["Purgar tokens Sanctum expirados"])
    end
    T --- T1 & T2 & T3 & T4 & T5 & T6
    T2 -.->|"include"| T3
```
