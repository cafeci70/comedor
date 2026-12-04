<?php
require_once __DIR__ . '/../../db_helper.php';

require_http_method('POST');
$session = require_api_role('secretaria');
$ejecutorUsuId = isset($session['api_usu_id']) ? (int) $session['api_usu_id'] : 0;

$alum_codigo = require_param('POST', 'alum_codigo');
$saldo = require_decimal_param('POST', 'saldo');

if ($saldo < 0) {
    send_json_error('El saldo no puede ser negativo', 400);
}

$conn = get_db_connection();
if (!$conn->begin_transaction()) {
    $conn->close();
    send_json_error('No se pudo iniciar la transacción de saldo', 500);
}

try {
    $alumnos = fetch_all_prepared(
        $conn,
        'SELECT a.alum_id, a.alum_saldo, a.alum_beca, u.usu_estado
         FROM alumnos a
         INNER JOIN usuario u ON u.usu_id = a.usu_id
         WHERE a.alum_codigo = ?
         LIMIT 1
         FOR UPDATE',
        's',
        array($alum_codigo)
    );
    if (empty($alumnos)) {
        $conn->rollback();
        $conn->close();
        send_json_error('Alumno no encontrado', 404);
    }
    if ($alumnos[0]['usu_estado'] !== 'activo') {
        $conn->rollback();
        $conn->close();
        send_json_error('La cuenta del alumno se encuentra inactiva', 409);
    }
    if ($alumnos[0]['alum_beca'] === 'si') {
        $conn->rollback();
        $conn->close();
        send_json_error('No se puede editar el saldo de un alumno becado', 400);
    }

    $alumId = (int) $alumnos[0]['alum_id'];
    $saldoAnterior = round((float) $alumnos[0]['alum_saldo'], 2);

    $affected = execute_prepared(
        $conn,
        'UPDATE alumnos SET alum_saldo = ? WHERE alum_id = ?',
        'di',
        array($saldo, $alumId)
    );

    if (abs($saldo - $saldoAnterior) >= 0.005) {
        $diferencia = round($saldo - $saldoAnterior, 2);
        $observacion = 'Ajuste directo en caja (S/ '
            . format_money_decimal($saldoAnterior)
            . ' -> S/ '
            . format_money_decimal($saldo)
            . ')';
        execute_prepared(
            $conn,
            'INSERT INTO movimientos_saldo
                (alum_id, ejecutado_por_usu_id, mov_tipo, mov_monto, mov_saldo_anterior, mov_saldo_nuevo, mov_observacion)
             VALUES (?, ?, ?, ?, ?, ?, ?)',
            'iisddds',
            array(
                $alumId,
                $ejecutorUsuId > 0 ? $ejecutorUsuId : null,
                'ajuste_manual',
                $diferencia,
                $saldoAnterior,
                $saldo,
                $observacion,
            )
        );
    }

    $conn->commit();
    $conn->close();
    send_json(array('ok' => true, 'mensaje' => 'Saldo actualizado correctamente', 'affected' => $affected));
} catch (Throwable $e) {
    $conn->rollback();
    $conn->close();
    send_json_error('Error interno al actualizar el saldo', 500);
}
