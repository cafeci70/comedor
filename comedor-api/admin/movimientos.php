<?php
/**
 * Auditoría de movimientos de saldo (recargas, ajustes manuales y consumos)
 * en el Panel Web del Administrador, con filtros y paginación SQL.
 */

require_once __DIR__ . '/reporte_helper.php';

reportes_require_auth();

$busqueda = isset($_GET['q']) ? trim((string) $_GET['q']) : '';
$tipo = isset($_GET['tipo']) ? trim((string) $_GET['tipo']) : 'todos';
$fecha = isset($_GET['fecha']) ? trim((string) $_GET['fecha']) : '';
if ($fecha !== '' && !preg_match('/^\d{4}-\d{2}-\d{2}$/', $fecha)) {
    $fecha = '';
}
$tiposPermitidos = array('todos', 'recarga', 'ajuste_manual', 'compras');
if (!in_array($tipo, $tiposPermitidos, true)) {
    $tipo = 'todos';
}

$pagParams = resolve_pagination_params(25, 100);

$where = array();
$types = '';
$params = array();

if ($busqueda !== '') {
    $like = '%' . $busqueda . '%';
    $where[] = '(a.alum_codigo LIKE ? OR a.alum_nombres LIKE ? OR a.alum_apellido_pa LIKE ? OR u.usu_codigo_dni LIKE ?)';
    $types .= 'ssss';
    $params[] = $like;
    $params[] = $like;
    $params[] = $like;
    $params[] = $like;
}

if ($tipo === 'recarga') {
    $where[] = "m.mov_tipo = 'recarga'";
} elseif ($tipo === 'ajuste_manual') {
    $where[] = "m.mov_tipo = 'ajuste_manual'";
} elseif ($tipo === 'compras') {
    $where[] = "m.mov_tipo IN ('compra_desayuno', 'compra_almuerzo', 'compra_cena')";
}

if ($fecha !== '') {
    $where[] = 'DATE(m.mov_fecha) = ?';
    $types .= 's';
    $params[] = $fecha;
}

$whereSql = empty($where) ? '' : (' WHERE ' . implode(' AND ', $where));
$fromSql = ' FROM movimientos_saldo m
             INNER JOIN alumnos a ON a.alum_id = m.alum_id
             LEFT JOIN usuario u ON u.usu_id = m.ejecutado_por_usu_id';

$conn = get_db_connection();

$summaryRows = fetch_all_prepared(
    $conn,
    'SELECT COUNT(*) AS total_movimientos,
            COALESCE(SUM(CASE WHEN m.mov_tipo = "recarga" THEN m.mov_monto ELSE 0 END), 0) AS total_recargado,
            COALESCE(SUM(CASE WHEN m.mov_monto < 0 THEN ABS(m.mov_monto) ELSE 0 END), 0) AS total_egresos'
        . $fromSql
        . $whereSql,
    $types,
    $params
);
$resumenFiltro = !empty($summaryRows) ? $summaryRows[0] : array(
    'total_movimientos' => 0,
    'total_recargado' => 0,
    'total_egresos' => 0,
);

$resultadoPaginado = fetch_paginated_prepared(
    $conn,
    'SELECT COUNT(*) AS total' . $fromSql . $whereSql,
    'SELECT m.mov_id,
            m.mov_tipo,
            m.mov_monto,
            m.mov_saldo_anterior,
            m.mov_saldo_nuevo,
            COALESCE(m.mov_observacion, "") AS mov_observacion,
            DATE_FORMAT(m.mov_fecha, "%Y-%m-%d %H:%i:%s") AS mov_fecha,
            a.alum_codigo,
            TRIM(CONCAT(COALESCE(a.alum_nombres, ""), " ", COALESCE(a.alum_apellido_pa, ""), " ", COALESCE(a.alum_apellido_ma, ""))) AS alum_nombre_completo,
            COALESCE(u.usu_codigo_dni, "sistema") AS responsable_codigo,
            COALESCE(TRIM(CONCAT(COALESCE(u.usu_nombre, ""), " ", COALESCE(u.usu_apellido, ""))), "Sistema") AS responsable_nombre,
            COALESCE(u.usu_rol, "sistema") AS responsable_rol'
        . $fromSql
        . $whereSql
        . ' ORDER BY m.mov_fecha DESC, m.mov_id DESC',
    $types,
    $params,
    $pagParams['page'],
    $pagParams['limit']
);
$movimientos = $resultadoPaginado['items'];
$paginacion = $resultadoPaginado['pagination'];
$conn->close();

$etiquetasTipo = array(
    'recarga' => array('label' => 'Recarga', 'badge' => 'badge-si'),
    'ajuste_manual' => array('label' => 'Ajuste caja', 'badge' => 'badge-warn'),
    'compra_desayuno' => array('label' => 'Compra desayuno', 'badge' => 'badge-no'),
    'compra_almuerzo' => array('label' => 'Compra almuerzo', 'badge' => 'badge-no'),
    'compra_cena' => array('label' => 'Compra cena', 'badge' => 'badge-no'),
);

admin_render_header('movimientos', 'Panel Administrador - Auditoría de Saldo');
?>

<section class="admin-card">
    <h2 class="admin-card-title">Auditoría de Movimientos de Saldo</h2>
    <p class="admin-card-subtitle">
        Registro auditable de cada recarga, ajuste manual en ventanilla de Secretaría y consumo de tickets con saldo, incluyendo el responsable y la variación exacta ante reclamos en caja.
    </p>

    <form class="admin-form-grid" method="get" action="movimientos.php" style="align-items:end;">
        <div class="admin-field">
            <label for="q">Alumno o código de personal</label>
            <input class="admin-input" type="text" id="q" name="q" value="<?php echo admin_esc($busqueda); ?>" placeholder="Código, nombre o DNI responsable">
        </div>
        <div class="admin-field">
            <label for="tipo">Tipo de movimiento</label>
            <select class="admin-select" id="tipo" name="tipo">
                <option value="todos"<?php echo $tipo === 'todos' ? ' selected' : ''; ?>>Todos los movimientos</option>
                <option value="recarga"<?php echo $tipo === 'recarga' ? ' selected' : ''; ?>>Solo recargas en caja</option>
                <option value="ajuste_manual"<?php echo $tipo === 'ajuste_manual' ? ' selected' : ''; ?>>Solo ajustes manuales</option>
                <option value="compras"<?php echo $tipo === 'compras' ? ' selected' : ''; ?>>Solo consumos de comida</option>
            </select>
        </div>
        <div class="admin-field">
            <label for="fecha">Fecha (opcional)</label>
            <input class="admin-input" type="date" id="fecha" name="fecha" value="<?php echo admin_esc($fecha); ?>">
        </div>
        <div class="admin-inline-actions">
            <button type="submit" class="admin-btn">Filtrar</button>
            <?php if ($busqueda !== '' || $tipo !== 'todos' || $fecha !== '') { ?>
                <a class="admin-btn admin-btn-secondary" href="movimientos.php">Limpiar</a>
            <?php } ?>
        </div>
    </form>
</section>

<div class="report-summary-banner">
    <span class="report-summary-title">
        Movimientos encontrados: <?php echo (int) $resumenFiltro['total_movimientos']; ?>
        · Recargado: S/ <?php echo admin_esc(format_money_decimal($resumenFiltro['total_recargado'])); ?>
    </span>
    <span class="report-summary-total">Egresos/consumos: S/ <?php echo admin_esc(format_money_decimal($resumenFiltro['total_egresos'])); ?></span>
</div>

<section class="admin-card">
    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead>
                <tr>
                    <th>Fecha y hora</th>
                    <th>Alumno</th>
                    <th>Tipo</th>
                    <th>Monto</th>
                    <th>Saldo ant. → nuevo</th>
                    <th>Responsable</th>
                    <th>Detalle</th>
                </tr>
            </thead>
            <tbody>
                <?php if (empty($movimientos)) { ?>
                    <tr><td colspan="7">No se encontraron movimientos con los filtros aplicados.</td></tr>
                <?php } else { ?>
                    <?php foreach ($movimientos as $mov) {
                        $monto = round((float) $mov['mov_monto'], 2);
                        $esPositivo = $monto >= 0;
                        $tipoInfo = isset($etiquetasTipo[$mov['mov_tipo']])
                            ? $etiquetasTipo[$mov['mov_tipo']]
                            : array('label' => $mov['mov_tipo'], 'badge' => 'badge-no');
                        ?>
                        <tr>
                            <td><?php echo admin_esc($mov['mov_fecha']); ?></td>
                            <td>
                                <strong><?php echo admin_esc($mov['alum_codigo']); ?></strong><br>
                                <span class="admin-helper-note" style="margin:0;"><?php echo admin_esc($mov['alum_nombre_completo']); ?></span>
                            </td>
                            <td>
                                <span class="badge <?php echo admin_esc($tipoInfo['badge']); ?>">
                                    <?php echo admin_esc($tipoInfo['label']); ?>
                                </span>
                            </td>
                            <td>
                                <strong class="<?php echo $esPositivo ? 'admin-positive-strong' : 'admin-danger-strong'; ?>">
                                    <?php echo ($esPositivo ? '+S/ ' : '-S/ ') . admin_esc(format_money_decimal(abs($monto))); ?>
                                </strong>
                            </td>
                            <td>S/ <?php echo admin_esc(format_money_decimal($mov['mov_saldo_anterior'])); ?> → <strong>S/ <?php echo admin_esc(format_money_decimal($mov['mov_saldo_nuevo'])); ?></strong></td>
                            <td>
                                <?php echo admin_esc($mov['responsable_nombre']); ?><br>
                                <span class="admin-helper-note" style="margin:0;">
                                    <?php echo admin_esc(utf8_ucfirst($mov['responsable_rol']) . ' · ' . $mov['responsable_codigo']); ?>
                                </span>
                            </td>
                            <td><?php echo admin_esc($mov['mov_observacion']); ?></td>
                        </tr>
                    <?php } ?>
                <?php } ?>
            </tbody>
        </table>
    </div>
    <?php admin_render_pagination('movimientos.php', $paginacion, array('q' => $busqueda, 'tipo' => $tipo, 'fecha' => $fecha)); ?>
</section>

<?php admin_render_footer(); ?>
