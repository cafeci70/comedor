<?php
require_once __DIR__ . '/../../resumen_ventas_helper.php';

require_http_method('GET');
require_api_role('secretaria');

$fechaSolicitada = null;
if (isset($_GET['fecha']) && trim((string) $_GET['fecha']) !== '') {
    $fechaSolicitada = require_date_param('GET', 'fecha');
}

$conn = get_db_connection();
$fecha = resolver_fecha_reporte($conn, $fechaSolicitada);
$resumen = obtener_resumen_ventas($conn, $fecha);
$conn->close();

send_json($resumen);
