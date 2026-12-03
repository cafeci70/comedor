<?php
require_once __DIR__ . '/../../turnos_helper.php';

require_http_method('POST');
require_api_role('secretaria');

$conn = get_db_connection();
$campos = leer_campos_menu_post($conn);

$mensaje = call_procedure_message(
    $conn,
    'registrar_menu',
    'ssssssssss',
    $campos
);
$conn->close();

if ($mensaje !== null && stripos($mensaje, 'Ya existe') !== false) {
    send_json_error($mensaje, 409);
}

send_json(array('ok' => true, 'mensaje' => $mensaje !== null ? $mensaje : 'Menú registrado correctamente'));
