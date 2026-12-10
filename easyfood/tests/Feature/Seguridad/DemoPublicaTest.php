<?php

namespace Tests\Feature\Seguridad;

use App\Http\Controllers\Api\V1\DemoPublicaController;
use App\Models\User;
use Database\Seeders\DatosDeDemoParaProduccion;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Route;
use Tests\Concerns\ActuaComoUsuario;
use Tests\Concerns\ArmaEscenarios;
use Tests\Concerns\VerificaRestricciones;
use Tests\TestCase;

/** Demo pública del portafolio: entrar con un clic por portal, solo lectura y apagada por defecto. */
class DemoPublicaTest extends TestCase
{
    use ActuaComoUsuario;
    use ArmaEscenarios;
    use RefreshDatabase;
    use VerificaRestricciones;

    private const DOMINIO = DatosDeDemoParaProduccion::DOMINIO;

    protected function setUp(): void
    {
        parent::setUp();
        // Una ruta de escritura cualquiera con el mismo grupo de middleware que la API.
        Route::middleware(['api', 'auth:sanctum'])->post('/api/v1/prueba-escritura', fn () => response()->json(['ok' => true]));
    }

    private function demoCargada(): void
    {
        $this->usuarioDeRol('provider', ['email' => DatosDeDemoParaProduccion::MARCADOR, 'status' => 'active']);
        $this->usuarioDeRol('company', ['email' => 'rrhh.nexo@'.self::DOMINIO, 'status' => 'active']);
        $this->usuarioDeRol('employee', ['email' => 'ana.ortega@nexo.'.self::DOMINIO, 'status' => 'active']);
    }

    public function test_esta_apagada_por_defecto(): void
    {
        config(['easylunch.demo_publica' => false]);
        $this->demoCargada();

        $this->postJson('/api/v1/demo/entrar', ['portal' => 'empresas'])->assertNotFound();
    }

    public function test_sin_datos_de_demo_responde_que_no_esta_disponible(): void
    {
        config(['easylunch.demo_publica' => true]);

        $this->postJson('/api/v1/demo/entrar', ['portal' => 'empresas'])
            ->assertStatus(503)
            ->assertJsonPath('codigo', 'demo_no_disponible');
    }

    public function test_rechaza_un_portal_que_no_existe(): void
    {
        config(['easylunch.demo_publica' => true]);
        $this->demoCargada();

        $this->postJson('/api/v1/demo/entrar', ['portal' => 'superusuario'])->assertStatus(422);
    }

    public function test_cada_portal_entra_con_su_cuenta_de_demo(): void
    {
        config(['easylunch.demo_publica' => true]);
        $this->demoCargada();

        $esperado = ['empresas' => 'company', 'comedores' => 'provider', 'empleados' => 'employee', 'admin' => 'admin'];
        foreach ($esperado as $portal => $rol) {
            $respuesta = $this->postJson('/api/v1/demo/entrar', ['portal' => $portal])->assertOk();
            $respuesta->assertJsonPath('demo', true)->assertJsonPath('user.role', $rol);
            $this->assertStringEndsWith(self::DOMINIO, $respuesta->json('user.email'), "{$portal} usa una cuenta de la demo");
            $this->assertNotEmpty($respuesta->json('token'));
        }
    }

    public function test_el_administrador_de_demo_se_crea_una_sola_vez(): void
    {
        config(['easylunch.demo_publica' => true]);
        $this->demoCargada();

        $this->postJson('/api/v1/demo/entrar', ['portal' => 'admin'])->assertOk();
        $this->postJson('/api/v1/demo/entrar', ['portal' => 'admin'])->assertOk();

        $this->assertSame(1, User::query()->where('email', 'admin@'.self::DOMINIO)->count());
    }

    public function test_el_token_de_demo_vence_y_solo_permite_consultar(): void
    {
        config(['easylunch.demo_publica' => true, 'easylunch.demo_publica_horas' => 2]);
        $this->demoCargada();

        $token = $this->postJson('/api/v1/demo/entrar', ['portal' => 'empresas'])->json('token');
        $guardado = User::query()->where('email', 'rrhh.nexo@'.self::DOMINIO)->firstOrFail()->tokens()->where('name', DemoPublicaController::NOMBRE_TOKEN)->firstOrFail();
        $this->assertNotNull($guardado->expires_at);
        $this->assertTrue($guardado->expires_at->between(now()->addMinutes(119), now()->addMinutes(121)));

        $this->withToken($token)->getJson('/api/auth/profile')->assertOk();
        $this->withToken($token)->postJson('/api/v1/prueba-escritura')
            ->assertStatus(403)
            ->assertJsonPath('codigo', 'demo_solo_lectura');
        $this->withToken($token)->postJson('/api/auth/logout')->assertOk();
    }

    public function test_la_misma_cuenta_con_su_sesion_normal_si_puede_escribir(): void
    {
        $this->demoCargada();
        $usuario = User::query()->where('email', 'rrhh.nexo@'.self::DOMINIO)->firstOrFail();

        $this->withToken($usuario->createToken('auth_token')->plainTextToken)
            ->postJson('/api/v1/prueba-escritura')
            ->assertOk();
    }

    public function test_el_boton_de_empleado_usa_la_cuenta_de_ejemplo_si_existe(): void
    {
        config(['easylunch.demo_publica' => true, 'easylunch.demo_publica_empleado' => 'empleado.ejemplo@easylunch.test']);
        $this->demoCargada();
        $this->usuarioDeRol('employee', ['email' => 'empleado.ejemplo@easylunch.test', 'status' => 'active']);

        $this->postJson('/api/v1/demo/entrar', ['portal' => 'empleados'])
            ->assertOk()
            ->assertJsonPath('user.email', 'empleado.ejemplo@easylunch.test');
    }

    public function test_las_cuentas_de_ejemplo_no_pueden_cambiar_su_perfil_aunque_entren_con_contrasena(): void
    {
        config(['easylunch.demo_cuentas_protegidas' => ['repartidor.ejemplo@easylunch.test']]);
        $protegida = $this->usuarioDeRol('driver', ['email' => 'repartidor.ejemplo@easylunch.test', 'status' => 'active']);
        $normal = $this->usuarioDeRol('driver', ['status' => 'active']);

        $this->withToken($protegida->createToken('auth_token')->plainTextToken)
            ->putJson('/api/auth/profile', ['name' => 'Otro nombre'])
            ->assertStatus(403)
            ->assertJsonPath('codigo', 'cuenta_de_ejemplo');
        $this->assertSame($protegida->name, $protegida->fresh()->name);

        $this->app['auth']->forgetGuards();
        $this->withToken($normal->createToken('auth_token')->plainTextToken)
            ->putJson('/api/auth/profile', ['name' => 'Nombre nuevo'])
            ->assertOk();
    }

    public function test_las_cuentas_de_ejemplo_si_pueden_usar_la_app(): void
    {
        config(['easylunch.demo_cuentas_protegidas' => ['cliente.app@easylunch.test']]);
        $cliente = $this->usuarioDeRol('customer', ['email' => 'cliente.app@easylunch.test', 'status' => 'active']);

        $this->withToken($cliente->createToken('auth_token')->plainTextToken)
            ->postJson('/api/v1/prueba-escritura')
            ->assertOk();
    }
}
