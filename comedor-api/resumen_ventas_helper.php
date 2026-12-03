<?php
require_once __DIR__ . '/turnos_helper.php';

/**
 * Resuelve una fecha válida en formato YYYY-MM-DD desde un parámetro recibido o usa CURDATE() de MySQL.
 *
 * @param mysqli $conn
 * @param string|null $rawFecha
 * @return string
 */
function resolver_fecha_reporte($conn, $rawFecha = null)
{
    $candidate = $rawFecha !== null ? trim((string) $rawFecha) : '';
    if ($candidate === '' && isset($_GET['fecha'])) {
        $candidate = trim((string) $_GET['fecha']);
    }
    if ($candidate !== ''
        && preg_match('/^(\d{4})-(\d{1,2})-(\d{1,2})$/', $candidate, $m)
        && checkdate((int) $m[2], (int) $m[3], (int) $m[1])) {
        return sprintf('%04d-%02d-%02d', (int) $m[1], (int) $m[2], (int) $m[3]);
    }
    $rows = fetch_all_prepared($conn, 'SELECT CURDATE() AS hoy');
    return !empty($rows) ? (string) $rows[0]['hoy'] : date('Y-m-d');
}

/**
 * Obtiene los nombres de menú, conteo de compras (becados vs no becados) y estado de entrega
 * (usados, pendientes, vencidos) para desayuno, almuerzo y cena.
 *
 * @param mysqli $conn
 * @param string $fecha
 * @return array
 */
function obtener_resumen_ventas($conn, $fecha)
{
    sincronizar_tickets_vencidos($conn);

    $menus = fetch_all_prepared(
        $conn,
        'SELECT menu_fecha, menu_desayuno, menu_almuerzo, menu_cena FROM menu WHERE menu_fecha = ? LIMIT 1',
        's',
        array($fecha)
    );
    $menuRow = !empty($menus) ? $menus[0] : array();

    $totales = fetch_all_prepared(
        $conn,
        "SELECT
            COALESCE(SUM(CASE WHEN c.comp_desayuno = 'si' AND a.alum_beca = 'si' THEN 1 ELSE 0 END), 0) AS des_becados,
            COALESCE(SUM(CASE WHEN c.comp_desayuno = 'si' AND a.alum_beca = 'no' THEN 1 ELSE 0 END), 0) AS des_nobecados,
            COALESCE(SUM(CASE WHEN c.comp_desayuno = 'si' AND c.comp_des_estado = 'usado' THEN 1 ELSE 0 END), 0) AS des_usados,
            COALESCE(SUM(CASE WHEN c.comp_desayuno = 'si' AND c.comp_des_estado = 'pendiente' THEN 1 ELSE 0 END), 0) AS des_pendientes,
            COALESCE(SUM(CASE WHEN c.comp_desayuno = 'si' AND c.comp_des_estado = 'vencido' THEN 1 ELSE 0 END), 0) AS des_vencidos,
            COALESCE(SUM(CASE WHEN c.comp_almuerzo = 'si' AND a.alum_beca = 'si' THEN 1 ELSE 0 END), 0) AS alm_becados,
            COALESCE(SUM(CASE WHEN c.comp_almuerzo = 'si' AND a.alum_beca = 'no' THEN 1 ELSE 0 END), 0) AS alm_nobecados,
            COALESCE(SUM(CASE WHEN c.comp_almuerzo = 'si' AND c.comp_alm_estado = 'usado' THEN 1 ELSE 0 END), 0) AS alm_usados,
            COALESCE(SUM(CASE WHEN c.comp_almuerzo = 'si' AND c.comp_alm_estado = 'pendiente' THEN 1 ELSE 0 END), 0) AS alm_pendientes,
            COALESCE(SUM(CASE WHEN c.comp_almuerzo = 'si' AND c.comp_alm_estado = 'vencido' THEN 1 ELSE 0 END), 0) AS alm_vencidos,
            COALESCE(SUM(CASE WHEN c.comp_cena = 'si' AND a.alum_beca = 'si' THEN 1 ELSE 0 END), 0) AS cen_becados,
            COALESCE(SUM(CASE WHEN c.comp_cena = 'si' AND a.alum_beca = 'no' THEN 1 ELSE 0 END), 0) AS cen_nobecados,
            COALESCE(SUM(CASE WHEN c.comp_cena = 'si' AND c.comp_cen_estado = 'usado' THEN 1 ELSE 0 END), 0) AS cen_usados,
            COALESCE(SUM(CASE WHEN c.comp_cena = 'si' AND c.comp_cen_estado = 'pendiente' THEN 1 ELSE 0 END), 0) AS cen_pendientes,
            COALESCE(SUM(CASE WHEN c.comp_cena = 'si' AND c.comp_cen_estado = 'vencido' THEN 1 ELSE 0 END), 0) AS cen_vencidos
         FROM compra c
         INNER JOIN alumnos a ON a.alum_id = c.alum_id
         WHERE c.comp_fecha = ?",
        's',
        array($fecha)
    );

    $turnos = obtener_estado_turnos($conn);
    $meta = turnos_columnas_meta();
    $row = !empty($totales) ? $totales[0] : array();
    $prefijos = array('desayuno' => 'des', 'almuerzo' => 'alm', 'cena' => 'cen');
    $resultado = array('fecha' => $fecha);

    foreach ($prefijos as $clave => $p) {
        $becados = isset($row[$p . '_becados']) ? (int) $row[$p . '_becados'] : 0;
        $noBecados = isset($row[$p . '_nobecados']) ? (int) $row[$p . '_nobecados'] : 0;
        $menuCol = $meta[$clave]['menu_col'];
        $nombre = isset($menuRow[$menuCol]) && $menuRow[$menuCol] !== null
            ? (string) $menuRow[$menuCol]
            : 'Sin menú registrado';

        $resultado[$clave] = array(
            'nombre' => $nombre,
            'becados' => $becados,
            'nobecados' => $noBecados,
            'total' => $becados + $noBecados,
            'usados' => isset($row[$p . '_usados']) ? (int) $row[$p . '_usados'] : 0,
            'pendientes' => isset($row[$p . '_pendientes']) ? (int) $row[$p . '_pendientes'] : 0,
            'vencidos' => isset($row[$p . '_vencidos']) ? (int) $row[$p . '_vencidos'] : 0,
            'habilitado' => $turnos[$clave]['habilitado'],
            'hora_inicio' => $turnos[$clave]['hora_inicio'],
            'hora_fin' => $turnos[$clave]['hora_fin'],
            'motivo' => $turnos[$clave]['motivo'],
        );
    }

    return $resultado;
}
