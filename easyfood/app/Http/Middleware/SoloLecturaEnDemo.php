<?php

namespace App\Http\Middleware;

use App\Http\Controllers\Api\V1\DemoPublicaController;
use Closure;
use Illuminate\Http\Request;
use Laravel\Sanctum\PersonalAccessToken;
use Symfony\Component\HttpFoundation\Response;

/**
 * Con un token de la demo pública solo se puede consultar: cualquier POST, PUT, PATCH o DELETE responde 403
 * (salvo cerrar sesión). Las cuentas de la demo que entran con su contraseña normal no se ven afectadas.
 */
class SoloLecturaEnDemo
{
    public const MENSAJE = 'Estás en la demo: puedes recorrer todo, pero no guardar cambios.';

    public function handle(Request $request, Closure $next): Response
    {
        $bearer = $request->bearerToken();
        if ($bearer && ! $request->isMethodSafe() && ! $request->is('api/auth/logout')) {
            $token = PersonalAccessToken::findToken($bearer);
            if ($token?->name === DemoPublicaController::NOMBRE_TOKEN) {
                return response()->json(['mensaje' => self::MENSAJE, 'message' => self::MENSAJE, 'codigo' => 'demo_solo_lectura'], 403);
            }
        }

        return $next($request);
    }
}
