<?php
/**
 * Permite al usuario autenticado en la aplicación Android ('alumno', 'secretaria' o 'validador')
 * cambiar su propia contraseña verificando primero su clave actual.
 */

require_once __DIR__ . '/db_helper.php';

require_http_method('POST');
$session = require_api_role(array('alumno', 'secretaria', 'validador'));
$usuId = isset($session['api_usu_id']) ? (int) $session['api_usu_id'] : 0;

if ($usuId <= 0) {
    send_json_error('Sesión de usuario inválida.', 401);
}

$claveActual = require_param('POST', 'clave_actual');
$claveNueva = require_param('POST', 'clave_nueva');
$claveConfirmar = require_param('POST', 'clave_confirmar');

if ($claveNueva !== $claveConfirmar) {
    send_json_error('La confirmación de la nueva clave no coincide.', 400);
}

$policyError = validate_password_policy($claveNueva);
if ($policyError !== null) {
    send_json_error($policyError, 400);
}

if ($claveNueva === $claveActual) {
    send_json_error('La nueva clave debe ser diferente a la actual.', 400);
}

$rateKey = (string) $usuId;
if (!rate_limit_check('cambiar_clave', $rateKey, 8, 300)) {
    send_json_error('Demasiados intentos fallidos. Espera unos minutos antes de reintentar.', 429);
}

$conn = get_db_connection();
$usuarios = fetch_all_prepared(
    $conn,
    "SELECT usu_id, usu_contrasena, usu_rol, usu_estado
     FROM usuario
     WHERE usu_id = ? AND usu_rol IN ('alumno', 'secretaria', 'validador') AND usu_estado = 'activo'
     LIMIT 1",
    'i',
    array($usuId)
);

if (empty($usuarios)) {
    $conn->close();
    send_json_error('Cuenta no disponible para esta operación.', 403);
}

$usuario = $usuarios[0];
if (!verify_stored_password($claveActual, $usuario['usu_contrasena'])) {
    $conn->close();
    rate_limit_record_failure('cambiar_clave', $rateKey, 8, 300);
    send_json_error('La clave actual es incorrecta.', 400);
}

$nuevoHash = password_hash($claveNueva, PASSWORD_BCRYPT);
execute_prepared(
    $conn,
    'UPDATE usuario SET usu_contrasena = ? WHERE usu_id = ?',
    'si',
    array($nuevoHash, $usuId)
);
$conn->close();

rate_limit_clear('cambiar_clave', $rateKey);
session_regenerate_id(true);

send_json(array(
    'ok' => true,
    'mensaje' => 'Contraseña actualizada correctamente.',
));
