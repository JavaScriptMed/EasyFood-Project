<?php

return [
    /*
    | Contraseña común de las cuentas de ejemplo que crea DatosDeEjemploSeeder (solo desarrollo y pruebas).
    | No se escribe en el repositorio: se define en el .env de cada quien (SEED_PASSWORD).
    */
    'contrasena_de_ejemplo' => env('SEED_PASSWORD'),

    /*
    | Cuentas: dónde vive el front (para armar los enlaces de los correos) y cuánto duran los enlaces.
    */
    'frontend_url' => env('FRONTEND_URL', 'http://localhost:3000'),
    'vigencia_invitacion_dias' => 7,
    'vigencia_restablecimiento_min' => 60,

    /*
    | Altas: precio por platillo del contrato con una empresa nueva cuando no se indica otro, y meses que dura el contrato.
    */
    'precio_por_platillo_empresa' => 130,
    'meses_de_contrato' => 6,

    /*
    | Demo pública (portafolio): POST /api/v1/demo/entrar da a cualquier visitante una sesión de SOLO LECTURA con una cuenta de la
    | demo (las que crea `easylunch:cargar-demo`), sin contraseña. Apagada por defecto: se enciende con DEMO_PUBLICA=true.
    */
    'demo_publica' => filter_var(env('DEMO_PUBLICA', false), FILTER_VALIDATE_BOOLEAN),
    'demo_publica_horas' => 2,
    // Cuenta con la que entra «Probar como empleado» (si no existe, se usa la primera de la demo cargada).
    'demo_publica_empleado' => env('DEMO_CUENTA_EMPLEADO', 'empleado.ejemplo@easylunch.test'),

    /*
    | Cuentas de ejemplo cuya contraseña es pública (las de las apps): con ellas se puede entrar y usar la app, pero no cambiar
    | sus datos de acceso ni su perfil, para que ningún visitante deje fuera a los demás. Correos separados por coma.
    | Las cuentas de la demo (@demo.easylunch.test) siempre quedan protegidas.
    */
    'demo_cuentas_protegidas' => array_values(array_filter(array_map('trim', explode(',', (string) env(
        'DEMO_CUENTAS_PROTEGIDAS',
        'empleado.ejemplo@easylunch.test,repartidor.ejemplo@easylunch.test,cliente.app@easylunch.test',
    ))))),
];
