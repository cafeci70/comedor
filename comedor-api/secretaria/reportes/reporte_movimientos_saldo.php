<?php
/**
 * Consulta paginada del historial auditable de movimientos de saldo para Secretaría.
 * Permite filtrar por código de alumno (`alum_codigo`) o texto de búsqueda (`q`).
 */

require_once __DIR__ . '/../../db_helper.php';

require_http_method('GET');
require_api_role('secretaria');

$alumCodigo = isset($_GET['alum_codigo']) ? trim((string) $_GET['alum_codigo']) : '';
$busqueda = isset($_GET['q']) ? trim((string) $_GET['q']) : '';
$pagParams = resolve_pagination_params(15, 100);

$where = array();
$types = '';
$params = array();

if ($alumCodigo !== '') {
    $where[] = 'a.alum_codigo = ?';
    $types .= 's';
    $params[] = $alumCodigo;
}

if ($busqueda !== '') {
    $like = '%' . $busqueda . '%';
    $where[] = '(a.alum_codigo LIKE ? OR a.alum_nombres LIKE ? OR a.alum_apellido_pa LIKE ?)';
    $types .= 'sss';
    $params[] = $like;
    $params[] = $like;
    $params[] = $like;
}

$whereSql = empty($where) ? '' : (' WHERE ' . implode(' AND ', $where));
$fromSql = ' FROM movimientos_saldo m
             INNER JOIN alumnos a ON a.alum_id = m.alum_id
             LEFT JOIN usuario u ON u.usu_id = m.ejecutado_por_usu_id';

$countSql = 'SELECT COUNT(*) AS total' . $fromSql . $whereSql;
$dataSql = 'SELECT m.mov_id,
                   m.mov_tipo,
                   m.mov_monto,
                   m.mov_saldo_anterior,
                   m.mov_saldo_nuevo,
                   COALESCE(m.mov_observacion, "") AS mov_observacion,
                   DATE_FORMAT(m.mov_fecha, "%Y-%m-%d %H:%i") AS mov_fecha,
                   a.alum_codigo,
                   TRIM(CONCAT(COALESCE(a.alum_nombres, ""), " ", COALESCE(a.alum_apellido_pa, ""), " ", COALESCE(a.alum_apellido_ma, ""))) AS alum_nombre_completo,
                   COALESCE(u.usu_codigo_dni, "sistema") AS responsable_codigo,
                   COALESCE(TRIM(CONCAT(COALESCE(u.usu_nombre, ""), " ", COALESCE(u.usu_apellido, ""))), "Sistema") AS responsable_nombre,
                   COALESCE(u.usu_rol, "sistema") AS responsable_rol'
    . $fromSql
    . $whereSql
    . ' ORDER BY m.mov_fecha DESC, m.mov_id DESC';

$conn = get_db_connection();
$res = fetch_paginated_prepared(
    $conn,
    $countSql,
    $dataSql,
    $types,
    $params,
    $pagParams['page'],
    $pagParams['limit']
);
$conn->close();

send_json(array(
    'ok' => true,
    'items' => $res['items'],
    'page' => $res['pagination']['page'],
    'limit' => $res['pagination']['limit'],
    'total' => $res['pagination']['total'],
    'total_pages' => $res['pagination']['total_pages'],
    'has_more' => $res['pagination']['has_more'],
));
