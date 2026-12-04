<?php
require_once __DIR__ . '/../../turnos_helper.php';

/**
 * Devuelve el ticket diario comprado para un turno específico junto con su estado actual
 * ('pendiente', 'usado' o 'vencido'), hora de validación y horario oficial del turno.
 *
 * @param string $turno 'desayuno', 'almuerzo' o 'cena'
 */
function enviar_reporte_ticket($turno)
{
    require_http_method('GET');
    $session = require_api_role('alumno');
    $id_alumno = require_int_param('GET', 'id_alumno');
    if ($id_alumno !== (int) $session['api_user_id']) {
        send_json_error('No autorizado para consultar el ticket de otro alumno', 403);
    }

    $meta = turnos_columnas_meta();
    if (!isset($meta[$turno])) {
        send_json_error('Turno no válido', 400);
    }
    $cols = $meta[$turno];

    $menuSelect = ($turno === 'desayuno')
        ? 'm.menu_desayuno'
        : (($turno === 'almuerzo')
            ? 'm.menu_alm_entrada, m.menu_alm_postre, m.menu_almuerzo, m.menu_alm_bebida'
            : 'm.menu_cen_entrada, m.menu_cen_postre, m.menu_cena, m.menu_cen_bebida');

    $conn = get_db_connection();
    sincronizar_tickets_vencidos($conn);
    $turnosConfig = obtener_estado_turnos($conn);

    $datos = fetch_all_prepared(
        $conn,
        "SELECT c.comp_id, c.comp_qr, c.comp_fecha, a.alum_nombres,
                c.{$cols['estado_col']} AS estado_ticket,
                DATE_FORMAT(c.{$cols['validado_col']}, '%H:%i') AS validado_en,
                {$menuSelect}
         FROM compra c
         INNER JOIN alumnos a ON a.alum_id = c.alum_id
         INNER JOIN menu m ON m.menu_id = c.menu_id
         WHERE c.comp_fecha = CURDATE()
           AND a.alum_id = ?
           AND c.{$cols['comp_col']} = 'si'",
        'i',
        array($id_alumno)
    );
    $conn->close();

    foreach ($datos as $idx => $fila) {
        $compId = isset($fila['comp_id']) ? (int) $fila['comp_id'] : 0;
        $token = isset($fila['comp_qr']) ? trim((string) $fila['comp_qr']) : '';
        $datos[$idx]['hora_inicio'] = $turnosConfig[$turno]['hora_inicio'];
        $datos[$idx]['hora_fin'] = $turnosConfig[$turno]['hora_fin'];
        $datos[$idx]['precio'] = $turnosConfig[$turno]['precio'];
        $datos[$idx]['qr_ttl_segundos'] = 60;
        $datos[$idx]['qr_payload'] = ($compId > 0 && $token !== '' && $token !== '####')
            ? qr_build_dynamic_payload($compId, $turno, $token)
            : '';
    }

    send_json($datos);
}
