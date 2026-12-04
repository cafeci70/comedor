<?php
require_once __DIR__ . '/../../db_helper.php';

require_http_method('GET');
require_api_role('secretaria');

$conn = get_db_connection();

if (!empty($_GET['paginated'])) {
    $pagParams = resolve_pagination_params(20, 100);
    $res = fetch_paginated_prepared(
        $conn,
        'SELECT COUNT(*) AS total FROM stock',
        'SELECT stoc_id, stoc_periodo, stoc_becados
         FROM stock
         ORDER BY stoc_id DESC',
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

$stock = fetch_all_prepared(
    $conn,
    'SELECT stoc_id, stoc_periodo, stoc_becados
     FROM stock
     ORDER BY stoc_id DESC
     LIMIT 100'
);
$conn->close();

send_json($stock);
