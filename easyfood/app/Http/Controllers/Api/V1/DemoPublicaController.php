<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Models\Role;
use App\Models\User;
use Database\Seeders\DatosDeDemoParaProduccion;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Str;

/**
 * Demo pública (portafolio): un visitante entra con un clic a un portal usando una cuenta de la demo, sin contraseña.
 * El token que recibe es de SOLO LECTURA (lo hace cumplir el middleware SoloLecturaEnDemo) y vence en unas horas.
 * Solo existe con DEMO_PUBLICA=true y usa las cuentas que crea `easylunch:cargar-demo`; las demás cuentas no se tocan.
 */
class DemoPublicaController extends Controller
{
    /** Nombre de los tokens de la demo pública: así los reconoce el middleware de solo lectura. */
    public const NOMBRE_TOKEN = 'demo-publica';

    public function entrar(Request $request): JsonResponse
    {
        abort_unless(config('easylunch.demo_publica'), 404);
        $datos = $request->validate(['portal' => 'required|string|in:admin,empresas,comedores,empleados']);

        $usuario = $this->cuenta($datos['portal']);
        if (! $usuario || $usuario->status !== 'active') {
            return response()->json(['mensaje' => 'La demo no está disponible en este momento.', 'codigo' => 'demo_no_disponible'], 503);
        }

        // Los tokens de demo que ya vencieron se borran para que no se acumulen.
        $usuario->tokens()->where('name', self::NOMBRE_TOKEN)->where('expires_at', '<', now())->delete();
        $horas = max(1, (int) config('easylunch.demo_publica_horas', 2));
        $token = $usuario->createToken(self::NOMBRE_TOKEN, ['*'], now()->addHours($horas))->plainTextToken;
        $usuario->load(['role', 'profile']);

        return response()->json([
            'message' => 'Entraste a la demo (solo lectura).',
            'token' => $token,
            'demo' => true,
            'user' => [
                'id' => $usuario->id,
                'name' => $usuario->name,
                'email' => $usuario->email,
                'role' => $usuario->role->name,
                'status' => $usuario->status,
                'profile' => $usuario->profile,
            ],
        ]);
    }

    /** La cuenta de la demo con la que entra cada portal (null si la demo no está cargada en este servidor). */
    private function cuenta(string $portal): ?User
    {
        $dominio = DatosDeDemoParaProduccion::DOMINIO;

        return match ($portal) {
            'empresas' => User::query()->where('email', "rrhh.nexo@{$dominio}")->first(),
            'comedores' => User::query()->where('email', DatosDeDemoParaProduccion::MARCADOR)->first(),
            'empleados' => User::query()->whereHas('role', fn ($q) => $q->where('name', 'employee'))
                ->where('email', (string) config('easylunch.demo_publica_empleado'))->first()
                ?? User::query()->whereHas('role', fn ($q) => $q->where('name', 'employee'))
                    ->where('email', 'like', "%@nexo.{$dominio}")->orderBy('id')->first(),
            'admin' => $this->adminDeDemo(),
        };
    }

    /** La demo no trae administrador: se crea uno la primera vez, con una contraseña al azar que nadie conoce (solo entra por aquí). */
    private function adminDeDemo(): ?User
    {
        if (! User::query()->where('email', DatosDeDemoParaProduccion::MARCADOR)->exists()) {
            return null; // la demo no está cargada
        }
        $rol = Role::query()->where('name', 'admin')->first();
        if (! $rol) {
            return null;
        }

        return User::query()->firstOrCreate(
            ['email' => 'admin@'.DatosDeDemoParaProduccion::DOMINIO],
            ['name' => 'Administración (demo)', 'role_id' => $rol->id, 'password' => Str::random(48), 'status' => 'active'],
        );
    }
}
