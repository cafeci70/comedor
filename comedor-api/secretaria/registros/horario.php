<?php
require_once __DIR__ . '/../../turnos_helper.php';

require_http_method('POST');
require_api_role('secretaria');

$conn = get_db_connection();
$turnos = obtener_estado_turnos($conn);
$desOn = !empty($turnos['desayuno']['habilitado']);
$almOn = !empty($turnos['almuerzo']['habilitado']);
$cenOn = !empty($turnos['cena']['habilitado']);

$fecha            = require_date_param('POST', 'fecha');
$desayuno         = menu_field_param('desayuno', $desOn);
$almuerzo_entrada = menu_field_param('almuerzo_entrada', $almOn);
$almuerzo_postre  = menu_field_param('almuerzo_postre', $almOn);
$almuerzo         = menu_field_param('almuerzo', $almOn);
$almuerzo_bebida  = menu_field_param('almuerzo_bebida', $almOn);
$cena_entrada     = menu_field_param('cena_entrada', $cenOn);
$cena_postre      = menu_field_param('cena_postre', $cenOn);
$cena             = menu_field_param('cena', $cenOn);
$cena_bebida      = menu_field_param('cena_bebida', $cenOn);

$mensaje = call_procedure_message(
    $conn,
    'registrar_menu',
    'ssssssssss',
    array(
        $fecha, $desayuno, $almuerzo_entrada, $almuerzo_postre, $almuerzo,
        $almuerzo_bebida, $cena_entrada, $cena_postre, $cena, $cena_bebida
    )
);
$conn->close();

if ($mensaje !== null && stripos($mensaje, 'Ya existe') !== false) {
    send_json_error($mensaje, 409);
}

send_json(array('ok' => true, 'mensaje' => $mensaje !== null ? $mensaje : 'Menú registrado correctamente'));
