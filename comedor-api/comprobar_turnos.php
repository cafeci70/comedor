<?php
/**
 * Devuelve el estado de habilitación de los 3 turnos del comedor (desayuno, almuerzo, cena)
 * configurado por el administrador. Accesible para Alumno y Secretaría autenticados.
 */

require_once __DIR__ . '/turnos_helper.php';

require_http_method('GET');
require_api_role(array('alumno', 'secretaria', 'validador'));

$conn = get_db_connection();
$turnos = obtener_estado_turnos($conn);
$conn->close();

send_json(array(
    'ok' => true,
    'turnos' => $turnos,
));
