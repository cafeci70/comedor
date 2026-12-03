<?php
/**
 * Resumen en vivo de atención en puerta de comedor para el rol 'validador':
 * sincroniza los tickets vencidos del día cuyo turno ya cerró y devuelve contadores de
 * vendidos, usados, pendientes y vencidos por turno.
 */

require_once __DIR__ . '/../turnos_helper.php';

require_http_method('GET');
require_api_role('validador');

$conn = get_db_connection();
sincronizar_tickets_vencidos($conn);

$reloj = obtener_reloj_mysql($conn);
$hoy = $reloj['fecha'];
$horaActual = $reloj['hora'];
$turnos = obtener_estado_turnos($conn);
$turnoSugerido = resolver_turno_sugerido($turnos, $horaActual);
$meta = turnos_columnas_meta();

$menus = fetch_all_prepared(
    $conn,
    'SELECT menu_desayuno, menu_almuerzo, menu_cena FROM menu WHERE menu_fecha = ? LIMIT 1',
    's',
    array($hoy)
);
$menuRow = !empty($menus) ? $menus[0] : array();

$totales = fetch_all_prepared(
    $conn,
    "SELECT
        COALESCE(SUM(CASE WHEN comp_desayuno = 'si' AND comp_des_estado = 'usado' THEN 1 ELSE 0 END), 0) AS des_usados,
        COALESCE(SUM(CASE WHEN comp_desayuno = 'si' AND comp_des_estado = 'pendiente' THEN 1 ELSE 0 END), 0) AS des_pendientes,
        COALESCE(SUM(CASE WHEN comp_desayuno = 'si' AND comp_des_estado = 'vencido' THEN 1 ELSE 0 END), 0) AS des_vencidos,
        COALESCE(SUM(CASE WHEN comp_almuerzo = 'si' AND comp_alm_estado = 'usado' THEN 1 ELSE 0 END), 0) AS alm_usados,
        COALESCE(SUM(CASE WHEN comp_almuerzo = 'si' AND comp_alm_estado = 'pendiente' THEN 1 ELSE 0 END), 0) AS alm_pendientes,
        COALESCE(SUM(CASE WHEN comp_almuerzo = 'si' AND comp_alm_estado = 'vencido' THEN 1 ELSE 0 END), 0) AS alm_vencidos,
        COALESCE(SUM(CASE WHEN comp_cena = 'si' AND comp_cen_estado = 'usado' THEN 1 ELSE 0 END), 0) AS cen_usados,
        COALESCE(SUM(CASE WHEN comp_cena = 'si' AND comp_cen_estado = 'pendiente' THEN 1 ELSE 0 END), 0) AS cen_pendientes,
        COALESCE(SUM(CASE WHEN comp_cena = 'si' AND comp_cen_estado = 'vencido' THEN 1 ELSE 0 END), 0) AS cen_vencidos
     FROM compra
     WHERE comp_fecha = ?",
    's',
    array($hoy)
);
$conn->close();

$row = !empty($totales) ? $totales[0] : array();
$prefijos = array('desayuno' => 'des', 'almuerzo' => 'alm', 'cena' => 'cen');
$turnosResumen = array();

foreach ($prefijos as $clave => $p) {
    $usados = isset($row[$p . '_usados']) ? (int) $row[$p . '_usados'] : 0;
    $pendientes = isset($row[$p . '_pendientes']) ? (int) $row[$p . '_pendientes'] : 0;
    $vencidos = isset($row[$p . '_vencidos']) ? (int) $row[$p . '_vencidos'] : 0;
    $menuCol = $meta[$clave]['menu_col'];

    $turnosResumen[$clave] = array(
        'nombre' => isset($menuRow[$menuCol]) && $menuRow[$menuCol] !== null ? (string) $menuRow[$menuCol] : 'Sin menú registrado',
        'habilitado' => $turnos[$clave]['habilitado'],
        'hora_inicio' => $turnos[$clave]['hora_inicio'],
        'hora_fin' => $turnos[$clave]['hora_fin'],
        'motivo' => $turnos[$clave]['motivo'],
        'usados' => $usados,
        'pendientes' => $pendientes,
        'vencidos' => $vencidos,
        'vendidos' => $usados + $pendientes + $vencidos,
    );
}

send_json(array(
    'ok' => true,
    'fecha' => $hoy,
    'hora_actual' => substr($horaActual, 0, 5),
    'turno_sugerido' => $turnoSugerido,
    'turnos' => $turnosResumen,
));
