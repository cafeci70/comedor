<?php
require_once __DIR__ . '/../../db_helper.php';

require_http_method('POST');
$session = require_api_role('secretaria');
$ejecutorUsuId = isset($session['api_usu_id']) ? (int) $session['api_usu_id'] : 0;

$alum_codigo = require_param('POST', 'alum_codigo');
$saldo       = require_decimal_param('POST', 'saldo');

if ($saldo <= 0) {
    send_json_error('El monto de recarga debe ser mayor a cero', 400);
}

$conn = get_db_connection();
$mensaje = call_procedure_message(
    $conn,
    'generar_recarga',
    'sdi',
    array($alum_codigo, $saldo, $ejecutorUsuId > 0 ? $ejecutorUsuId : null)
);
$conn->close();

$ok = ($mensaje !== null && stripos($mensaje, 'recarg') !== false);
$status = $ok ? 200 : ($mensaje === 'Alumno no encontrado' ? 404 : 409);
send_json(
    array(
        'ok' => $ok,
        'mensaje' => $mensaje !== null ? $mensaje : 'Operación procesada',
    ),
    $status
);
