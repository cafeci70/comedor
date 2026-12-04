<?php
require_once __DIR__ . '/db_helper.php';

/**
 * Metadatos de columnas por turno para compras, estados QR y menús.
 *
 * @return array
 */
function turnos_columnas_meta()
{
    return array(
        'desayuno' => array(
            'label' => 'Desayuno',
            'comp_col' => 'comp_desayuno',
            'estado_col' => 'comp_des_estado',
            'validado_col' => 'comp_des_validado_en',
            'validador_col' => 'comp_des_validador_id',
            'menu_col' => 'menu_desayuno',
            'default_inicio' => '07:00',
            'default_fin' => '09:30',
            'default_precio' => '2.50',
        ),
        'almuerzo' => array(
            'label' => 'Almuerzo',
            'comp_col' => 'comp_almuerzo',
            'estado_col' => 'comp_alm_estado',
            'validado_col' => 'comp_alm_validado_en',
            'validador_col' => 'comp_alm_validador_id',
            'menu_col' => 'menu_almuerzo',
            'default_inicio' => '12:00',
            'default_fin' => '14:30',
            'default_precio' => '5.00',
        ),
        'cena' => array(
            'label' => 'Cena',
            'comp_col' => 'comp_cena',
            'estado_col' => 'comp_cen_estado',
            'validado_col' => 'comp_cen_validado_en',
            'validador_col' => 'comp_cen_validador_id',
            'menu_col' => 'menu_cena',
            'default_inicio' => '18:00',
            'default_fin' => '20:30',
            'default_precio' => '4.00',
        ),
    );
}

/**
 * Devuelve la fecha y hora actuales directamente desde MySQL (ya sincronizado con APP_TIMEZONE).
 *
 * @param mysqli $conn
 * @return array Claves 'fecha' (YYYY-MM-DD) y 'hora' (HH:MM:SS).
 */
function obtener_reloj_mysql($conn)
{
    $rows = fetch_all_prepared(
        $conn,
        "SELECT CURDATE() AS fecha, TIME_FORMAT(CURTIME(), '%H:%i:%s') AS hora",
        '',
        array()
    );
    if (!empty($rows)) {
        return array(
            'fecha' => (string) $rows[0]['fecha'],
            'hora' => (string) $rows[0]['hora'],
        );
    }
    return array(
        'fecha' => date('Y-m-d'),
        'hora' => date('H:i:s'),
    );
}

/**
 * Devuelve la configuración vigente de habilitación y horarios para los 3 turnos del comedor.
 *
 * @param mysqli $conn
 * @return array Mapa indexado por 'desayuno', 'almuerzo' y 'cena'.
 */
function obtener_estado_turnos($conn)
{
    $meta = turnos_columnas_meta();
    $estado = array();
    foreach ($meta as $clave => $info) {
        $estado[$clave] = array(
            'habilitado' => true,
            'hora_inicio' => $info['default_inicio'],
            'hora_fin' => $info['default_fin'],
            'precio' => $info['default_precio'],
            'motivo' => '',
            'actualizado_en' => '',
        );
    }

    $rows = fetch_all_prepared(
        $conn,
        "SELECT turno, habilitado,
                TIME_FORMAT(hora_inicio, '%H:%i') AS hora_inicio,
                TIME_FORMAT(hora_fin, '%H:%i') AS hora_fin,
                ROUND(precio, 2) AS precio,
                motivo, actualizado_en
         FROM configuracion_turnos",
        '',
        array()
    );

    foreach ($rows as $row) {
        $clave = isset($row['turno']) ? (string) $row['turno'] : '';
        if (isset($estado[$clave])) {
            $estado[$clave] = array(
                'habilitado' => isset($row['habilitado']) ? ($row['habilitado'] === 'si') : true,
                'hora_inicio' => !empty($row['hora_inicio']) ? (string) $row['hora_inicio'] : $meta[$clave]['default_inicio'],
                'hora_fin' => !empty($row['hora_fin']) ? (string) $row['hora_fin'] : $meta[$clave]['default_fin'],
                'precio' => isset($row['precio']) && $row['precio'] !== null
                    ? format_money_decimal($row['precio'])
                    : $meta[$clave]['default_precio'],
                'motivo' => isset($row['motivo']) && $row['motivo'] !== null ? trim((string) $row['motivo']) : '',
                'actualizado_en' => isset($row['actualizado_en']) ? (string) $row['actualizado_en'] : '',
            );
        }
    }

    return $estado;
}

/**
 * Marca automáticamente como 'vencido' cualquier ticket comprado en estado 'pendiente'
 * cuya fecha ya pasó o cuya hora de fin de atención del día actual ya concluyó.
 *
 * @param mysqli $conn
 */
function sincronizar_tickets_vencidos($conn)
{
    $turnos = obtener_estado_turnos($conn);
    $meta = turnos_columnas_meta();

    foreach ($meta as $clave => $cols) {
        $horaFin = $turnos[$clave]['hora_fin'] . ':59';
        $sql = "UPDATE compra
                SET {$cols['estado_col']} = 'vencido'
                WHERE {$cols['comp_col']} = 'si'
                  AND {$cols['estado_col']} = 'pendiente'
                  AND (comp_fecha < CURDATE() OR (comp_fecha = CURDATE() AND CURTIME() > ?))";
        execute_prepared($conn, $sql, 's', array($horaFin));
    }
}

/**
 * Determina el turno sugerido según la hora actual del servidor MySQL.
 *
 * @param array $turnos
 * @param string $horaActualHHMMSS
 * @return string 'desayuno', 'almuerzo' o 'cena'
 */
function resolver_turno_sugerido($turnos, $horaActualHHMMSS)
{
    $hhmm = substr((string) $horaActualHHMMSS, 0, 5);
    foreach (array('desayuno', 'almuerzo', 'cena') as $turno) {
        $ini = $turnos[$turno]['hora_inicio'];
        $fin = $turnos[$turno]['hora_fin'];
        if ($hhmm >= $ini && $hhmm <= $fin) {
            return $turno;
        }
    }
    if ($hhmm <= $turnos['desayuno']['hora_fin']) {
        return 'desayuno';
    }
    if ($hhmm <= $turnos['almuerzo']['hora_fin']) {
        return 'almuerzo';
    }
    return 'cena';
}

/**
 * Resuelve un campo POST para el formulario de menú: obligatorio si el turno está activo
 * y opcional (con respaldo 'No disponible') si el turno fue deshabilitado por el administrador.
 *
 * @param string $paramKey
 * @param bool $turnoHabilitado
 * @param string $fallback
 * @return string
 */
function menu_field_param($paramKey, $turnoHabilitado, $fallback = 'No disponible')
{
    if ($turnoHabilitado) {
        return require_param('POST', $paramKey);
    }
    $val = isset($_POST[$paramKey]) ? trim((string) $_POST[$paramKey]) : '';
    return $val !== '' ? $val : $fallback;
}

/**
 * Lee y valida en orden los 10 campos comunes de registro/edición de menú diario
 * según la habilitación vigente de cada turno.
 *
 * @param mysqli $conn
 * @return array Lista ordenada [fecha, desayuno, alm_entrada, alm_postre, almuerzo, alm_bebida, cen_entrada, cen_postre, cena, cen_bebida].
 */
function leer_campos_menu_post($conn)
{
    $turnos = obtener_estado_turnos($conn);
    $desOn = !empty($turnos['desayuno']['habilitado']);
    $almOn = !empty($turnos['almuerzo']['habilitado']);
    $cenOn = !empty($turnos['cena']['habilitado']);

    return array(
        require_date_param('POST', 'fecha'),
        menu_field_param('desayuno', $desOn),
        menu_field_param('almuerzo_entrada', $almOn),
        menu_field_param('almuerzo_postre', $almOn),
        menu_field_param('almuerzo', $almOn),
        menu_field_param('almuerzo_bebida', $almOn),
        menu_field_param('cena_entrada', $cenOn),
        menu_field_param('cena_postre', $cenOn),
        menu_field_param('cena', $cenOn),
        menu_field_param('cena_bebida', $cenOn),
    );
}
