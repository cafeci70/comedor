<?php
/**
 * Endpoint unificado de inicio de sesión para la aplicación Android.
 * Autentica los roles operativos móviles ('alumno', 'secretaria', 'validador')
 * desde la tabla maestra `usuario`, bloqueando el acceso móvil a administradores.
 */

require_once __DIR__ . '/db_helper.php';

require_http_method('POST');

$codigo = require_param('POST', 'codigo');
$clave = require_param('POST', 'clave');

if (!rate_limit_check('login_movil', $codigo)) {
    send_json_error('Demasiados intentos fallidos. Espere unos minutos.', 429);
}

$conn = get_db_connection();
$usuarios = fetch_all_prepared(
    $conn,
    'SELECT usu_id, usu_nombre, usu_apellido, usu_direccion, usu_celular,
            usu_codigo_dni, usu_correo, usu_contrasena, usu_rol, usu_estado
     FROM usuario
     WHERE usu_codigo_dni = ?
     LIMIT 1',
    's',
    array($codigo)
);

if (empty($usuarios) || !verify_stored_password($clave, $usuarios[0]['usu_contrasena'])) {
    $conn->close();
    rate_limit_record_failure('login_movil', $codigo);
    send_json_error('Código o clave incorrectos', 401);
}

$usuario = $usuarios[0];
if ($usuario['usu_estado'] !== 'activo') {
    $conn->close();
    send_json_error('Tu cuenta se encuentra inactiva. Contacta al administrador.', 403);
}

$rol = (string) $usuario['usu_rol'];
if ($rol === 'administrador') {
    $conn->close();
    send_json_error('El administrador debe ingresar únicamente desde el panel web.', 403);
}

if ($rol === 'alumno') {
    $alumnos = fetch_all_prepared(
        $conn,
        'SELECT alum_id, usu_id, alum_nombres, alum_apellido_pa, alum_apellido_ma,
                alum_codigo, alum_correo, alum_celular, alum_saldo, alum_beca
         FROM alumnos
         WHERE usu_id = ?
         LIMIT 1',
        'i',
        array((int) $usuario['usu_id'])
    );
    $conn->close();

    if (empty($alumnos)) {
        send_json_error('Perfil de alumno no encontrado', 404);
    }

    rate_limit_clear('login_movil', $codigo);
    $alumno = $alumnos[0];
    api_login_session('alumno', $alumno['alum_id'], $alumno['alum_codigo'], $usuario['usu_id']);
    send_json(array(
        'ok' => true,
        'role' => 'alumno',
        'perfil' => $alumno,
    ));
    exit;
}

if ($rol === 'secretaria' || $rol === 'validador') {
    $conn->close();
    rate_limit_clear('login_movil', $codigo);
    unset($usuario['usu_contrasena']);
    api_login_session($rol, $usuario['usu_id'], $usuario['usu_codigo_dni'], $usuario['usu_id']);
    send_json(array(
        'ok' => true,
        'role' => $rol,
        'perfil' => $usuario,
    ));
    exit;
}

$conn->close();
send_json_error('Rol de usuario no admitido en la aplicación', 403);
