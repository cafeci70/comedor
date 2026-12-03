<?php
require_once __DIR__ . '/db_helper.php';

require_http_method('POST');

$codigo = require_param('POST', 'codigo');
$clave = require_param('POST', 'clave');

if (!rate_limit_check('login_alumno', $codigo)) {
    send_json_error('Demasiados intentos fallidos. Espere unos minutos.', 429);
}

$conn = get_db_connection();
$datos = fetch_all_prepared(
    $conn,
    "SELECT a.alum_id, a.usu_id, a.alum_nombres, a.alum_apellido_pa, a.alum_apellido_ma,
            a.alum_correo, a.alum_celular, a.alum_saldo, a.alum_beca, a.alum_codigo,
            u.usu_contrasena, u.usu_estado
     FROM alumnos a
     INNER JOIN usuario u ON u.usu_id = a.usu_id
     WHERE a.alum_codigo = ? AND u.usu_rol = 'alumno'
     LIMIT 1",
    's',
    array($codigo)
);
$conn->close();

if (empty($datos) || !verify_stored_password($clave, $datos[0]['usu_contrasena'])) {
    rate_limit_record_failure('login_alumno', $codigo);
    send_json_error('Código o clave incorrectos', 401);
}

if ($datos[0]['usu_estado'] !== 'activo') {
    send_json_error('Tu cuenta se encuentra inactiva. Contacta al administrador.', 403);
}

rate_limit_clear('login_alumno', $codigo);
$alumno = $datos[0];
unset($alumno['usu_contrasena'], $alumno['usu_estado']);

api_login_session('alumno', $alumno['alum_id'], $alumno['alum_codigo'], $alumno['usu_id']);
send_json(array($alumno));
