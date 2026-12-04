<?php
/**
 * Restablece la contraseña de una cuenta móvil ('alumno', 'secretaria' o 'validador')
 * validando un código temporal de 6 dígitos emitido previamente desde el Panel Web Admin.
 */

require_once __DIR__ . '/db_helper.php';

require_http_method('POST');

$codigo = require_param('POST', 'codigo');
$otp = require_param('POST', 'otp');
$claveNueva = require_param('POST', 'clave_nueva');
$claveConfirmar = require_param('POST', 'clave_confirmar');

if (!preg_match('/^\d{6}$/', $otp)) {
    send_json_error('El código temporal debe tener exactamente 6 dígitos numéricos.', 400);
}

if ($claveNueva !== $claveConfirmar) {
    send_json_error('La confirmación de la nueva clave no coincide.', 400);
}

$policyError = validate_password_policy($claveNueva);
if ($policyError !== null) {
    send_json_error($policyError, 400);
}

if (!rate_limit_check('recuperar_clave', $codigo, 8, 300)) {
    send_json_error('Demasiados intentos fallidos. Espera unos minutos o solicita un nuevo código.', 429);
}

$conn = get_db_connection();
if (!$conn->begin_transaction()) {
    $conn->close();
    send_json_error('No se pudo iniciar la operación de recuperación.', 500);
}

try {
    $usuarios = fetch_all_prepared(
        $conn,
        "SELECT usu_id, usu_codigo_dni
         FROM usuario
         WHERE usu_codigo_dni = ? AND usu_estado = 'activo' AND usu_rol IN ('alumno', 'secretaria', 'validador')
         LIMIT 1
         FOR UPDATE",
        's',
        array($codigo)
    );

    if (empty($usuarios)) {
        $conn->rollback();
        $conn->close();
        rate_limit_record_failure('recuperar_clave', $codigo, 8, 300);
        send_json_error('Código temporal inválido o expirado.', 400);
    }

    $usuId = (int) $usuarios[0]['usu_id'];
    $registros = fetch_all_prepared(
        $conn,
        'SELECT rec_id, rec_codigo_hash, rec_intentos, (rec_expira_en < NOW()) AS expirado
         FROM recuperacion_claves
         WHERE usu_id = ? AND rec_usado_en IS NULL
         ORDER BY rec_id DESC
         LIMIT 1
         FOR UPDATE',
        'i',
        array($usuId)
    );

    if (empty($registros)) {
        $conn->rollback();
        $conn->close();
        rate_limit_record_failure('recuperar_clave', $codigo, 8, 300);
        send_json_error('No hay un código temporal activo. Solicita uno al Administrador.', 400);
    }

    $rec = $registros[0];
    $recId = (int) $rec['rec_id'];
    if (!empty($rec['expirado'])) {
        execute_prepared(
            $conn,
            'UPDATE recuperacion_claves SET rec_usado_en = NOW() WHERE rec_id = ?',
            'i',
            array($recId)
        );
        $conn->commit();
        $conn->close();
        rate_limit_record_failure('recuperar_clave', $codigo, 8, 300);
        send_json_error('El código temporal expiró. Solicita uno nuevo al Administrador.', 400);
    }

    $otpHash = hash('sha256', $otp);
    if (!hash_equals((string) $rec['rec_codigo_hash'], $otpHash)) {
        $nuevosIntentos = ((int) $rec['rec_intentos']) + 1;
        if ($nuevosIntentos >= 5) {
            execute_prepared(
                $conn,
                'UPDATE recuperacion_claves SET rec_intentos = ?, rec_usado_en = NOW() WHERE rec_id = ?',
                'ii',
                array($nuevosIntentos, $recId)
            );
            $conn->commit();
            $conn->close();
            rate_limit_record_failure('recuperar_clave', $codigo, 8, 300);
            send_json_error('Se alcanzó el máximo de intentos permitidos. Solicita un nuevo código temporal.', 400);
        }

        execute_prepared(
            $conn,
            'UPDATE recuperacion_claves SET rec_intentos = ? WHERE rec_id = ?',
            'ii',
            array($nuevosIntentos, $recId)
        );
        $conn->commit();
        $conn->close();
        rate_limit_record_failure('recuperar_clave', $codigo, 8, 300);
        send_json_error('Código temporal incorrecto.', 400);
    }

    $nuevoHash = password_hash($claveNueva, PASSWORD_BCRYPT);
    execute_prepared(
        $conn,
        'UPDATE usuario SET usu_contrasena = ? WHERE usu_id = ?',
        'si',
        array($nuevoHash, $usuId)
    );
    execute_prepared(
        $conn,
        'UPDATE recuperacion_claves SET rec_usado_en = NOW() WHERE usu_id = ? AND rec_usado_en IS NULL',
        'i',
        array($usuId)
    );

    $conn->commit();
    $conn->close();

    rate_limit_clear('recuperar_clave', $codigo);
    rate_limit_clear('login_movil', $codigo);

    send_json(array(
        'ok' => true,
        'mensaje' => 'Contraseña restablecida correctamente. Ya puedes iniciar sesión.',
    ));
    exit;
} catch (Throwable $e) {
    if (isset($conn) && $conn instanceof mysqli) {
        @$conn->rollback();
        @$conn->close();
    }
    send_json_error('No se pudo restablecer la clave en este momento.', 500);
}
