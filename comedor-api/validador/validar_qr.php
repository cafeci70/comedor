<?php
/**
 * Valida y canjea un ticket QR de alumno en puerta de comedor.
 * Acceso exclusivo para el rol 'validador'.
 *
 * Acepta:
 * - qr: texto completo del QR ("TICKET:...|TIPO:ALMUERZO|...|TOKEN:...") o token directo
 * - codigo: código del alumno (respaldo manual cuando no se usa cámara)
 * - turno: 'desayuno' | 'almuerzo' | 'cena' (opcional si ya viene TIPO: en el QR)
 */

require_once __DIR__ . '/../turnos_helper.php';

require_http_method('POST');
$session = require_api_role('validador');
$validadorUsuId = isset($session['api_usu_id']) ? (int) $session['api_usu_id'] : (int) $session['api_user_id'];

$rawQr = isset($_POST['qr']) ? trim((string) $_POST['qr']) : '';
$rawCodigo = isset($_POST['codigo']) ? trim((string) $_POST['codigo']) : '';
$rawTurno = isset($_POST['turno']) ? strtolower(trim((string) $_POST['turno'])) : '';

$token = '';
$codigoQr = '';
$fechaQr = '';
$turnoQr = '';
$compIdQr = 0;
$tsQr = '';
$sigQr = '';

if ($rawQr !== '') {
    if (strpos($rawQr, '|') !== false) {
        $partes = explode('|', $rawQr);
        foreach ($partes as $parte) {
            $kv = explode(':', $parte, 2);
            if (count($kv) === 2) {
                $k = strtoupper(trim($kv[0]));
                $v = trim($kv[1]);
                if ($k === 'TICKET') {
                    $compIdQr = (int) $v;
                } elseif ($k === 'TOKEN') {
                    $token = $v;
                } elseif ($k === 'CODIGO') {
                    $codigoQr = $v;
                } elseif ($k === 'TIPO') {
                    $turnoQr = strtolower($v);
                } elseif ($k === 'FECHA') {
                    $fechaQr = $v;
                } elseif ($k === 'TS') {
                    $tsQr = $v;
                } elseif ($k === 'SIG') {
                    $sigQr = $v;
                }
            }
        }
    } else {
        $token = $rawQr;
    }
}

$turno = $turnoQr !== '' ? $turnoQr : $rawTurno;
$metaMap = turnos_columnas_meta();
if (!isset($metaMap[$turno])) {
    send_json_error('Debes indicar o escanear un turno válido (desayuno, almuerzo o cena).', 400);
}

$codigoBusqueda = $rawCodigo !== '' ? $rawCodigo : $codigoQr;
if ($token === '' && $codigoBusqueda === '') {
    send_json_error('Ingresa el código del alumno o escanea el código QR.', 400);
}

$cols = $metaMap[$turno];
$conn = get_db_connection();
$reloj = obtener_reloj_mysql($conn);
$hoy = $reloj['fecha'];
$horaActual = $reloj['hora'];

if ($fechaQr !== '' && $fechaQr !== $hoy) {
    // Si el QR corresponde a un día anterior, marcarlo como vencido si seguía pendiente.
    sincronizar_tickets_vencidos($conn);
    $conn->close();
    send_json(array(
        'ok' => false,
        'codigo_estado' => 'VENCIDO',
        'turno' => $turno,
        'mensaje' => 'Ticket vencido: corresponde al ' . $fechaQr . ' y no al día de hoy (' . $hoy . '). Sin reembolso.',
        'hora_actual' => substr($horaActual, 0, 5),
    ));
    exit;
}

$turnos = obtener_estado_turnos($conn);
$turnoConfig = $turnos[$turno];
if (empty($turnoConfig['habilitado'])) {
    $conn->close();
    $motivo = $turnoConfig['motivo'] !== '' ? $turnoConfig['motivo'] : 'Turno deshabilitado por el administrador.';
    send_json(array(
        'ok' => false,
        'codigo_estado' => 'TURNO_DESHABILITADO',
        'turno' => $turno,
        'mensaje' => $motivo,
        'hora_actual' => substr($horaActual, 0, 5),
    ));
    exit;
}

$horaIni = $turnoConfig['hora_inicio'] . ':00';
$horaFin = $turnoConfig['hora_fin'] . ':59';

$conn->begin_transaction();
try {
    $useToken = ($token !== '' && $token !== '####');
    if ($rawQr !== '' && !$useToken) {
        $conn->rollback();
        $conn->close();
        send_json(array(
            'ok' => false,
            'codigo_estado' => 'QR_INVALIDO',
            'turno' => $turno,
            'mensaje' => 'El código QR escaneado no es un ticket válido.',
            'hora_actual' => substr($horaActual, 0, 5),
        ));
        exit;
    }

    $whereFilter = $useToken ? 'c.comp_qr = ?' : 'a.alum_codigo = ?';
    $paramValue = $useToken ? $token : $codigoBusqueda;
    $sql = "SELECT c.comp_id, c.comp_qr, c.comp_fecha, c.{$cols['comp_col']} AS comprado,
                   c.{$cols['estado_col']} AS estado_ticket,
                   DATE_FORMAT(c.{$cols['validado_col']}, '%H:%i:%s') AS validado_hora,
                   a.alum_id, a.alum_codigo, a.alum_nombres, a.alum_apellido_pa, a.alum_apellido_ma, a.alum_beca,
                   m.{$cols['menu_col']} AS nombre_menu
            FROM compra c
            INNER JOIN alumnos a ON a.alum_id = c.alum_id
            INNER JOIN menu m ON m.menu_id = c.menu_id
            WHERE c.comp_fecha = CURDATE() AND {$whereFilter}
            LIMIT 1 FOR UPDATE";
    $rows = fetch_all_prepared($conn, $sql, 's', array($paramValue));

    if (empty($rows) || $rows[0]['comprado'] !== 'si') {
        $conn->rollback();
        $conn->close();
        send_json(array(
            'ok' => false,
            'codigo_estado' => 'NO_ENCONTRADO',
            'turno' => $turno,
            'mensaje' => 'No existe ticket de ' . utf8_lower($cols['label']) . ' comprado para hoy con ese código o QR.',
            'hora_actual' => substr($horaActual, 0, 5),
        ));
        exit;
    }

    $ticket = $rows[0];
    $nombreCompleto = trim($ticket['alum_nombres'] . ' ' . $ticket['alum_apellido_pa'] . ' ' . $ticket['alum_apellido_ma']);
    $payloadBase = array(
        'turno' => $turno,
        'turno_label' => $cols['label'],
        'hora_inicio' => $turnoConfig['hora_inicio'],
        'hora_fin' => $turnoConfig['hora_fin'],
        'hora_actual' => substr($horaActual, 0, 5),
        'alumno' => array(
            'codigo' => (string) $ticket['alum_codigo'],
            'nombre_completo' => $nombreCompleto,
            'beca' => (string) $ticket['alum_beca'],
            'menu' => $ticket['nombre_menu'] !== null ? (string) $ticket['nombre_menu'] : '',
        ),
    );

    $estadoActual = (string) $ticket['estado_ticket'];

    // Protección anti-captura: cuando se valida escaneando QR, exige firma HMAC y ventana temporal vigente.
    if ($rawQr !== '') {
        if ($compIdQr > 0 && $compIdQr !== (int) $ticket['comp_id']) {
            $conn->rollback();
            $conn->close();
            send_json(array_merge($payloadBase, array(
                'ok' => false,
                'codigo_estado' => 'QR_INVALIDO',
                'mensaje' => 'El QR no corresponde al identificador del ticket. Verifica el código del alumno.',
            )));
            exit;
        }
        if ($tsQr === '' || $sigQr === '' || !ctype_digit((string) $tsQr)) {
            $conn->rollback();
            $conn->close();
            send_json(array_merge($payloadBase, array(
                'ok' => false,
                'codigo_estado' => 'QR_EXPIRADO_CAPTURA',
                'mensaje' => 'QR estático o sin firma vigente. Pide al alumno mostrar el ticket actualizado en vivo o valida por código.',
            )));
            exit;
        }
        $qrCheck = qr_verify_dynamic_signature(
            (int) $ticket['comp_id'],
            $turno,
            (string) $ticket['comp_qr'],
            (int) $tsQr,
            $sigQr,
            1
        );
        if ($qrCheck === 'invalido') {
            $conn->rollback();
            $conn->close();
            send_json(array_merge($payloadBase, array(
                'ok' => false,
                'codigo_estado' => 'QR_INVALIDO',
                'mensaje' => 'Código QR adulterado o firma inválida. Verifica al alumno por su código.',
            )));
            exit;
        }
        if ($qrCheck === 'expirado') {
            $conn->rollback();
            $conn->close();
            send_json(array_merge($payloadBase, array(
                'ok' => false,
                'codigo_estado' => 'QR_EXPIRADO_CAPTURA',
                'mensaje' => 'QR desactualizado (posible captura de pantalla). Solicita al alumno mostrar el QR en vivo o valida con su código.',
            )));
            exit;
        }
    }

    if ($estadoActual === 'usado') {
        $conn->commit();
        $conn->close();
        $horaUso = !empty($ticket['validado_hora']) ? (string) $ticket['validado_hora'] : '--:--';
        send_json(array_merge($payloadBase, array(
            'ok' => false,
            'codigo_estado' => 'YA_USADO',
            'mensaje' => 'Ticket YA UTILIZADO hoy a las ' . $horaUso . '. No entregar otra ración.',
            'validado_hora' => $horaUso,
        )));
        exit;
    }

    if ($estadoActual === 'vencido' || $horaActual > $horaFin) {
        if ($estadoActual === 'pendiente') {
            execute_prepared(
                $conn,
                "UPDATE compra SET {$cols['estado_col']} = 'vencido' WHERE comp_id = ?",
                'i',
                array((int) $ticket['comp_id'])
            );
        }
        $conn->commit();
        $conn->close();
        send_json(array_merge($payloadBase, array(
            'ok' => false,
            'codigo_estado' => 'VENCIDO',
            'mensaje' => 'Ticket VENCIDO: el horario de ' . utf8_lower($cols['label'])
                . ' cerró a las ' . $turnoConfig['hora_fin'] . '. Sin reembolso.',
        )));
        exit;
    }

    if ($horaActual < $horaIni) {
        $conn->rollback();
        $conn->close();
        send_json(array_merge($payloadBase, array(
            'ok' => false,
            'codigo_estado' => 'FUERA_DE_HORARIO',
            'mensaje' => 'Aún no inicia la atención de ' . utf8_lower($cols['label'])
                . ' (inicia a las ' . $turnoConfig['hora_inicio'] . ').',
        )));
        exit;
    }

    // Ticket vigente dentro del horario de atención -> marcar como usado atómicamente.
    execute_prepared(
        $conn,
        "UPDATE compra
         SET {$cols['estado_col']} = 'usado',
             {$cols['validado_col']} = NOW(),
             {$cols['validador_col']} = ?
         WHERE comp_id = ?",
        'ii',
        array($validadorUsuId, (int) $ticket['comp_id'])
    );
    $conn->commit();
    $conn->close();

    send_json(array_merge($payloadBase, array(
        'ok' => true,
        'codigo_estado' => 'VALIDO',
        'mensaje' => 'Ticket válido · Entregar ' . utf8_lower($cols['label']),
        'validado_hora' => substr($horaActual, 0, 8),
    )));
    exit;
} catch (Throwable $e) {
    if (isset($conn) && $conn instanceof mysqli) {
        @$conn->rollback();
        @$conn->close();
    }
    send_json_error('No se pudo validar el ticket en este momento.', 500);
}
