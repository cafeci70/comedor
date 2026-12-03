<?php
require_once __DIR__ . '/../../turnos_helper.php';

require_http_method('POST');
require_api_role('secretaria');

$conn = get_db_connection();
$turnos = obtener_estado_turnos($conn);
$desOn = !empty($turnos['desayuno']['habilitado']);
$almOn = !empty($turnos['almuerzo']['habilitado']);
$cenOn = !empty($turnos['cena']['habilitado']);

$menu_id          = require_int_param('POST', 'id_menu');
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

$duplicados = fetch_all_prepared(
    $conn,
    'SELECT menu_id FROM menu WHERE menu_fecha = ? AND menu_id <> ? LIMIT 1',
    'si',
    array($fecha, $menu_id)
);
if (!empty($duplicados)) {
    $conn->close();
    send_json_error('Ya existe otro menú registrado para esa fecha', 409);
}

$affected = execute_prepared(
    $conn,
    'UPDATE menu
     SET menu_fecha = ?, menu_desayuno = ?, menu_alm_entrada = ?, menu_alm_postre = ?,
         menu_almuerzo = ?, menu_alm_bebida = ?, menu_cen_entrada = ?, menu_cen_postre = ?,
         menu_cena = ?, menu_cen_bebida = ?
     WHERE menu_id = ?',
    'ssssssssssi',
    array(
        $fecha, $desayuno, $almuerzo_entrada, $almuerzo_postre, $almuerzo,
        $almuerzo_bebida, $cena_entrada, $cena_postre, $cena, $cena_bebida, $menu_id
    )
);
$conn->close();

send_json(array('ok' => true, 'mensaje' => 'Menú actualizado correctamente', 'affected' => $affected));
