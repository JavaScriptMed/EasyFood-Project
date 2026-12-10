<?php

namespace App\Http\Middleware;

use App\Models\User;
use Closure;
use Database\Seeders\DatosDeDemoParaProduccion;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

/**
 * Las cuentas de ejemplo con contraseña pública (config easylunch.demo_cuentas_protegidas) y las de la demo
 * (@demo.easylunch.test) pueden usar la app, pero no cambiar su perfil ni sus datos de acceso.
 */
class ProtegerCuentasDeDemo
{
    public const MENSAJE = 'Esta es una cuenta de ejemplo: no se pueden cambiar sus datos.';

    public static function estaProtegida(?User $usuario): bool
    {
        if (! $usuario) {
            return false;
        }
        $correo = mb_strtolower($usuario->email);

        return str_ends_with($correo, DatosDeDemoParaProduccion::DOMINIO)
            || in_array($correo, array_map('mb_strtolower', (array) config('easylunch.demo_cuentas_protegidas', [])), true);
    }

    public function handle(Request $request, Closure $next): Response
    {
        if (! $request->isMethodSafe() && $request->is('api/auth/profile') && $request->bearerToken()
            && self::estaProtegida($request->user('sanctum'))) {
            return response()->json(['mensaje' => self::MENSAJE, 'message' => self::MENSAJE, 'codigo' => 'cuenta_de_ejemplo'], 403);
        }

        return $next($request);
    }
}
