<?php
require_once __DIR__ . '/../../db_helper.php';

require_http_method('GET');
require_api_role(array('alumno', 'secretaria'));

$conn = get_db_connection();

if (!empty($_GET['paginated'])) {
    $pagParams = resolve_pagination_params(20, 100);
    $res = fetch_paginated_prepared(
        $conn,
        'SELECT COUNT(*) AS total FROM menu',
        'SELECT menu_id, menu_fecha, menu_desayuno, menu_alm_entrada, menu_alm_postre,
                menu_almuerzo, menu_alm_bebida, menu_cen_entrada, menu_cen_postre,
                menu_cena, menu_cen_bebida
         FROM menu
         ORDER BY menu_fecha DESC',
        '',
        array(),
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
    exit;
}

$horario = fetch_all_prepared(
    $conn,
    'SELECT menu_id, menu_fecha, menu_desayuno, menu_alm_entrada, menu_alm_postre,
            menu_almuerzo, menu_alm_bebida, menu_cen_entrada, menu_cen_postre,
            menu_cena, menu_cen_bebida
     FROM menu
     ORDER BY menu_fecha DESC
     LIMIT 100'
);
$conn->close();

send_json($horario);
