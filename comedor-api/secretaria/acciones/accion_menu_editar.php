<?php
require_once __DIR__ . '/../../turnos_helper.php';

require_http_method('POST');
require_api_role('secretaria');

$conn = get_db_connection();
$menu_id = require_int_param('POST', 'id_menu');
$campos = leer_campos_menu_post($conn);
$fecha = $campos[0];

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

$params = $campos;
$params[] = $menu_id;
$affected = execute_prepared(
    $conn,
    'UPDATE menu
     SET menu_fecha = ?, menu_desayuno = ?, menu_alm_entrada = ?, menu_alm_postre = ?,
         menu_almuerzo = ?, menu_alm_bebida = ?, menu_cen_entrada = ?, menu_cen_postre = ?,
         menu_cena = ?, menu_cen_bebida = ?
     WHERE menu_id = ?',
    'ssssssssssi',
    $params
);
$conn->close();

send_json(array('ok' => true, 'mensaje' => 'Menú actualizado correctamente', 'affected' => $affected));
