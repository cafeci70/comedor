<?php
require_once __DIR__ . '/../resumen_ventas_helper.php';
require_once __DIR__ . '/auth.php';

/**
 * Escapa texto HTML de forma segura en UTF-8.
 *
 * @param mixed $valor
 * @return string
 */
function admin_esc($valor)
{
    return htmlspecialchars((string) $valor, ENT_QUOTES, 'UTF-8');
}

/**
 * Almacena temporalmente en la sesión del administrador el resultado de un OTP generado
 * para mostrarlo una sola vez tras la redirección POST-Redirect-GET.
 *
 * @param array $otpData
 */
function admin_store_flash_otp($otpData)
{
    $_SESSION['admin_flash_otp'] = array(
        'otp' => isset($otpData['otp']) ? (string) $otpData['otp'] : '',
        'codigo' => isset($otpData['codigo']) ? (string) $otpData['codigo'] : '',
        'nombre' => isset($otpData['nombre']) ? (string) $otpData['nombre'] : '',
        'expira_minutos' => isset($otpData['expira_minutos']) ? (int) $otpData['expira_minutos'] : 15,
    );
}

/**
 * Renderiza (y consume de la sesión) el banner destacado del código temporal de recuperación.
 */
function admin_render_flash_otp_banner()
{
    if (!isset($_GET['msg']) || $_GET['msg'] !== 'otp' || empty($_SESSION['admin_flash_otp'])) {
        return;
    }
    $flash = $_SESSION['admin_flash_otp'];
    unset($_SESSION['admin_flash_otp']);
    if (empty($flash['otp'])) {
        return;
    }
    ?>
    <div class="admin-alert admin-alert-ok" style="line-height:1.6;">
        <strong>Código temporal de recuperación generado para <?php echo admin_esc($flash['nombre']); ?> (<?php echo admin_esc($flash['codigo']); ?>):</strong>
        <code style="font-size:18px;font-weight:bold;letter-spacing:2px;padding:2px 8px;margin:0 4px;background:var(--bg-surface);border:1px solid var(--alert-ok-border);border-radius:4px;"><?php echo admin_esc($flash['otp']); ?></code>
        <br>
        <span>Entrega este código de 6 dígitos al titular para que cambie su clave en la app (<em>¿Olvidaste tu clave?</em>). Caduca en <?php echo (int) $flash['expira_minutos']; ?> minutos y es de un solo uso.</span>
    </div>
    <?php
}

/**
 * Renderiza la cabecera común del Panel Web de Administrador con barra de navegación.
 *
 * @param string $activeTab Pestaña activa: 'reportes', 'alumnos' o 'secretarias'.
 * @param string $pageTitle Título HTML de la página.
 */
function admin_render_header($activeTab, $pageTitle)
{
    if (!headers_sent()) {
        header('Content-Type: text/html; charset=utf-8');
    }
    $nombreAdmin = isset($_SESSION['comedor_nombre']) ? (string) $_SESSION['comedor_nombre'] : 'Administrador';
    $tabs = array(
        'reportes' => array('href' => 'index.php', 'label' => 'Reportes'),
        'turnos' => array('href' => 'turnos.php', 'label' => 'Turnos'),
        'alumnos' => array('href' => 'alumnos.php', 'label' => 'Alumnos'),
        'movimientos' => array('href' => 'movimientos.php', 'label' => 'Movimientos'),
        'secretarias' => array('href' => 'secretarias.php', 'label' => 'Secretaría'),
        'validadores' => array('href' => 'validadores.php', 'label' => 'Validadores'),
    );
    ?>
<!DOCTYPE HTML>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><?php echo admin_esc($pageTitle); ?></title>
    <?php admin_render_theme_head(); ?>
    <style type="text/css">
        * { box-sizing: border-box; }
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 16px;
            background: var(--bg-page);
            color: var(--text-main);
            transition: background-color 0.2s ease, color 0.2s ease;
        }
        .admin-shell {
            max-width: 1100px;
            margin: 0 auto;
        }
        .admin-navbar {
            background: var(--bg-surface);
            border: 1px solid var(--border-color);
            border-radius: 8px;
            padding: 12px 16px;
            margin-bottom: 16px;
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
        }
        .admin-brand {
            font-weight: bold;
            color: var(--text-accent);
            font-size: 16px;
        }
        .admin-nav-links {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }
        .admin-nav-links a {
            text-decoration: none;
            padding: 7px 12px;
            border-radius: 5px;
            color: var(--text-accent);
            font-weight: bold;
            background: var(--bg-pill);
        }
        .admin-nav-links a.active {
            background: var(--btn-bg);
            color: var(--btn-text);
        }
        .admin-user-box {
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
            font-size: 14px;
            color: var(--text-muted);
        }
        .topbar {
            margin: 0 0 14px 0;
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
        }
        .fecha-form {
            display: flex;
            align-items: center;
            gap: 8px;
            flex-wrap: wrap;
        }
        .fecha-form input[type="date"],
        .admin-input,
        .admin-select {
            padding: 7px 9px;
            border: 1px solid var(--border-input);
            border-radius: 4px;
            color: var(--text-main);
            background: var(--bg-surface);
            font-size: 14px;
        }
        .admin-input:disabled {
            background: var(--bg-subtle);
            color: var(--text-muted);
        }
        .admin-btn {
            padding: 8px 14px;
            background: var(--btn-bg);
            color: var(--btn-text);
            border: 0;
            border-radius: 4px;
            cursor: pointer;
            font-weight: bold;
            text-decoration: none;
            display: inline-block;
            font-size: 14px;
        }
        .admin-btn:hover {
            background: var(--btn-hover);
        }
        .admin-btn-secondary {
            background: var(--btn-secondary-bg);
        }
        .admin-btn-secondary:hover {
            background: var(--btn-secondary-hover);
        }
        .titulo-principal {
            text-align: center;
            margin: 8px 0 18px 0;
            color: var(--text-accent);
        }
        .admin-card-title {
            margin-top: 0;
            color: var(--text-accent);
        }
        .admin-card-title-inline {
            margin: 0;
            color: var(--text-accent);
        }
        .admin-card-subtitle {
            margin-top: 0;
            color: var(--text-muted);
            font-size: 13px;
        }
        .admin-helper-note {
            font-size: 12px;
            color: var(--text-muted);
            margin: 0 0 12px 0;
        }
        .admin-danger-strong {
            color: var(--text-danger);
        }
        .admin-positive-strong {
            color: var(--alert-ok-text);
        }
        .badge-warn {
            background: var(--bg-banner);
            color: var(--text-accent-strong);
        }
        .admin-pagination {
            margin-top: 14px;
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
            font-size: 13px;
        }
        .admin-page-info {
            color: var(--text-muted);
        }
        .admin-page-links {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
            align-items: center;
        }
        .admin-page-btn {
            display: inline-block;
            padding: 5px 10px;
            border-radius: 4px;
            border: 1px solid var(--border-input);
            background: var(--bg-pill);
            color: var(--text-accent);
            text-decoration: none;
            font-weight: bold;
        }
        .admin-page-btn.active {
            background: var(--btn-bg);
            color: var(--btn-text);
            border-color: var(--btn-bg);
        }
        .admin-page-btn.disabled {
            opacity: 0.45;
            pointer-events: none;
        }
        .report-summary-banner {
            background: var(--bg-banner);
            border: 1px solid var(--border-input);
            border-radius: 8px;
            padding: 12px 16px;
            margin-bottom: 16px;
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
        }
        .report-summary-title {
            font-weight: bold;
            color: var(--text-accent-strong);
            font-size: 16px;
        }
        .report-summary-total {
            background: var(--btn-bg);
            color: var(--btn-text);
            padding: 6px 14px;
            border-radius: 20px;
            font-weight: bold;
            font-size: 14px;
        }
        .charts-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
            gap: 16px;
        }
        .chart-card,
        .admin-card {
            background: var(--bg-surface);
            border: 1px solid var(--border-color);
            border-radius: 8px;
            padding: 18px;
            margin-bottom: 16px;
        }
        .chart-card {
            display: flex;
            flex-direction: column;
            gap: 14px;
            margin-bottom: 0;
            width: 100%;
        }
        .meal-header {
            display: flex;
            flex-direction: column;
            gap: 4px;
        }
        .meal-status-line {
            font-size: 12px;
            color: var(--text-muted);
        }
        .meal-tag {
            display: inline-block;
            align-self: flex-start;
            background: var(--bg-tag);
            color: var(--text-accent);
            padding: 3px 10px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
            letter-spacing: 0.4px;
        }
        .meal-name {
            margin: 0;
            font-size: 20px;
            color: var(--text-strong);
        }
        .meal-metrics {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 10px;
        }
        .metric-box {
            background: var(--bg-subtle);
            border: 1px solid var(--border-soft);
            border-radius: 6px;
            padding: 10px 8px;
            text-align: center;
        }
        .metric-label {
            font-size: 12px;
            color: var(--text-muted);
            margin-bottom: 4px;
        }
        .metric-value {
            font-size: 22px;
            font-weight: bold;
            color: var(--text-accent);
        }
        .metric-value.secondary {
            color: var(--text-main);
        }
        .chart-box {
            width: 100%;
            min-height: 250px;
            background: var(--bg-surface);
        }
        .chart-empty {
            min-height: 220px;
            border: 1px dashed var(--border-input);
            border-radius: 8px;
            background: var(--bg-subtle);
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            text-align: center;
            padding: 20px;
            color: var(--text-muted);
        }
        .chart-empty strong {
            color: var(--text-accent);
            margin-bottom: 6px;
            font-size: 15px;
        }
        .admin-form-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
            gap: 12px;
        }
        .admin-field label {
            display: block;
            font-weight: bold;
            font-size: 13px;
            margin-bottom: 4px;
            color: var(--text-main);
        }
        .admin-field .admin-input,
        .admin-field .admin-select {
            width: 100%;
        }
        .admin-actions {
            margin-top: 14px;
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }
        .admin-alert {
            padding: 10px 14px;
            border-radius: 6px;
            margin-bottom: 14px;
            font-weight: bold;
        }
        .admin-alert-ok {
            background: var(--alert-ok-bg);
            color: var(--alert-ok-text);
            border: 1px solid var(--alert-ok-border);
        }
        .admin-alert-err {
            background: var(--alert-err-bg);
            color: var(--alert-err-text);
            border: 1px solid var(--alert-err-border);
        }
        .admin-table-wrap {
            overflow-x: auto;
        }
        .admin-table {
            width: 100%;
            border-collapse: collapse;
            font-size: 14px;
        }
        .admin-table th,
        .admin-table td {
            padding: 9px 10px;
            border-bottom: 1px solid var(--border-soft);
            text-align: left;
        }
        .admin-table th {
            background: var(--bg-table-head);
            color: var(--text-accent);
        }
        .badge {
            display: inline-block;
            padding: 3px 8px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
        }
        .badge-si {
            background: var(--alert-ok-bg);
            color: var(--alert-ok-text);
        }
        .badge-no {
            background: var(--badge-no-bg);
            color: var(--badge-no-text);
        }
        .badge-inactivo {
            background: var(--alert-err-bg);
            color: var(--alert-err-text);
        }
        .admin-btn-small {
            padding: 4px 10px;
            font-size: 12px;
        }
        .admin-inline-actions {
            display: flex;
            align-items: center;
            gap: 8px;
            flex-wrap: wrap;
        }
    </style>
</head>
<body>
<div class="admin-shell">
    <header class="admin-navbar">
        <div class="admin-brand">Comedor · Panel Administrador</div>
        <nav class="admin-nav-links" aria-label="Navegación administrador">
            <?php foreach ($tabs as $key => $tab) {
                $classAttr = ($key === $activeTab) ? ' class="active"' : '';
                ?>
                <a href="<?php echo admin_esc($tab['href']); ?>"<?php echo $classAttr; ?>><?php echo admin_esc($tab['label']); ?></a>
            <?php } ?>
        </nav>
        <div class="admin-user-box">
            <?php admin_render_theme_toggle(); ?>
            <span><?php echo admin_esc($nombreAdmin); ?></span>
            <?php reportes_render_logout_link(); ?>
        </div>
    </header>
<?php
}

/**
 * Cierra el contenedor principal HTML del Panel Administrador.
 */
function admin_render_footer()
{
    ?>
</div>
<?php admin_render_theme_script(); ?>
</body>
</html>
<?php
}

/**
 * Renderiza controles de paginación reutilizables preservando los filtros GET actuales.
 *
 * @param string $baseScript Nombre del archivo PHP destino (ej. 'alumnos.php').
 * @param array $pagination Arreglo devuelto por build_pagination_meta().
 * @param array $queryParams Filtros GET adicionales que deben conservarse al cambiar de página.
 */
function admin_render_pagination($baseScript, $pagination, $queryParams = array())
{
    $total = (int) $pagination['total'];
    $page = (int) $pagination['page'];
    $totalPages = (int) $pagination['total_pages'];
    $from = (int) $pagination['from'];
    $to = (int) $pagination['to'];

    $buildUrl = function ($targetPage) use ($baseScript, $queryParams) {
        $params = array();
        foreach ($queryParams as $k => $v) {
            if ($v !== '' && $v !== null) {
                $params[$k] = $v;
            }
        }
        $params['page'] = $targetPage;
        return $baseScript . '?' . http_build_query($params);
    };
    ?>
    <div class="admin-pagination">
        <span class="admin-page-info">
            <?php if ($total === 0) { ?>
                Sin registros para mostrar.
            <?php } else { ?>
                Mostrando <?php echo $from; ?>–<?php echo $to; ?> de <?php echo $total; ?> registros (Página <?php echo $page; ?> de <?php echo $totalPages; ?>)
            <?php } ?>
        </span>
        <?php if ($totalPages > 1) {
            $startPage = max(1, $page - 2);
            $endPage = min($totalPages, $page + 2);
            ?>
            <nav class="admin-page-links" aria-label="Paginación">
                <a class="admin-page-btn<?php echo $page <= 1 ? ' disabled' : ''; ?>"
                   href="<?php echo admin_esc($buildUrl(max(1, $page - 1))); ?>">← Anterior</a>
                <?php for ($p = $startPage; $p <= $endPage; $p++) { ?>
                    <a class="admin-page-btn<?php echo $p === $page ? ' active' : ''; ?>"
                       href="<?php echo admin_esc($buildUrl($p)); ?>"><?php echo $p; ?></a>
                <?php } ?>
                <a class="admin-page-btn<?php echo $page >= $totalPages ? ' disabled' : ''; ?>"
                   href="<?php echo admin_esc($buildUrl(min($totalPages, $page + 1))); ?>">Siguiente →</a>
            </nav>
        <?php } ?>
    </div>
    <?php
}

/**
 * Renderiza la tarjeta de reporte diario para un turno con paleta adaptable claro/oscuro
 * y gráfico Highcharts cuando existen tickets vendidos, o estado vacío legible cuando es 0.
 *
 * @param string $containerId
 * @param string $turnoLabel
 * @param array $comida Arreglo con claves 'nombre', 'becados', 'nobecados' y 'total'.
 */
function admin_render_meal_report_card($containerId, $turnoLabel, $comida)
{
    $jsonFlags = JSON_UNESCAPED_UNICODE | JSON_HEX_TAG | JSON_HEX_AMP | JSON_HEX_APOS | JSON_HEX_QUOT;
    $containerJs = json_encode($containerId, $jsonFlags);
    $becadosInt = (int) $comida['becados'];
    $noBecadosInt = (int) $comida['nobecados'];
    $totalInt = (int) $comida['total'];
    $usadosInt = isset($comida['usados']) ? (int) $comida['usados'] : 0;
    $pendientesInt = isset($comida['pendientes']) ? (int) $comida['pendientes'] : 0;
    $vencidosInt = isset($comida['vencidos']) ? (int) $comida['vencidos'] : 0;
    $horaIni = isset($comida['hora_inicio']) ? (string) $comida['hora_inicio'] : '--:--';
    $horaFin = isset($comida['hora_fin']) ? (string) $comida['hora_fin'] : '--:--';
    $habilitado = !isset($comida['habilitado']) || !empty($comida['habilitado']);
    $motivo = isset($comida['motivo']) ? trim((string) $comida['motivo']) : '';
    ?>
    <article class="chart-card">
        <div class="meal-header">
            <div class="admin-inline-actions" style="justify-content:space-between;">
                <span class="meal-tag"><?php echo admin_esc($turnoLabel); ?> · <?php echo admin_esc($horaIni . ' - ' . $horaFin); ?></span>
                <?php if (!$habilitado) { ?>
                    <span class="badge badge-inactivo">Turno deshabilitado</span>
                <?php } ?>
            </div>
            <h3 class="meal-name"><?php echo admin_esc($comida['nombre']); ?></h3>
            <div class="meal-status-line">
                Usados: <strong><?php echo $usadosInt; ?></strong> ·
                Pendientes: <strong><?php echo $pendientesInt; ?></strong> ·
                Vencidos: <strong class="admin-danger-strong"><?php echo $vencidosInt; ?></strong>
            </div>
        </div>

        <div class="meal-metrics">
            <div class="metric-box">
                <div class="metric-label">Total vendidos</div>
                <div class="metric-value"><?php echo $totalInt; ?></div>
            </div>
            <div class="metric-box">
                <div class="metric-label">Becados</div>
                <div class="metric-value"><?php echo $becadosInt; ?></div>
            </div>
            <div class="metric-box">
                <div class="metric-label">No becados</div>
                <div class="metric-value secondary"><?php echo $noBecadosInt; ?></div>
            </div>
        </div>

        <?php if ($totalInt > 0) { ?>
            <div class="chart-box" id="<?php echo admin_esc($containerId); ?>"></div>
            <script type="text/javascript">
            (function () {
                var c = window.comedorGetChartTheme ? window.comedorGetChartTheme() : {
                    surface: '#ffffff',
                    borderInput: '#b8d1cc',
                    textMain: '#1d3b36',
                    slice1: '#00695c',
                    slice2: '#4db6ac'
                };
                Highcharts.chart(<?php echo $containerJs; ?>, {
                    chart: {
                        backgroundColor: c.surface,
                        plotBackgroundColor: c.surface,
                        plotBorderWidth: 0,
                        plotShadow: false,
                        height: 250,
                        type: 'pie',
                        style: {
                            fontFamily: 'Arial, sans-serif'
                        }
                    },
                    colors: [c.slice1, c.slice2],
                    accessibility: {
                        enabled: false
                    },
                    credits: {
                        enabled: false
                    },
                    title: {
                        text: null
                    },
                    tooltip: {
                        backgroundColor: c.surface,
                        borderColor: c.borderInput,
                        style: {
                            color: c.textMain
                        },
                        pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b> ({point.y})'
                    },
                    plotOptions: {
                        pie: {
                            allowPointSelect: true,
                            cursor: 'pointer',
                            innerSize: '45%',
                            borderColor: c.surface,
                            borderWidth: 2,
                            dataLabels: {
                                enabled: true,
                                format: '<b>{point.name}</b>: {point.y} ({point.percentage:.1f}%)',
                                style: {
                                    color: c.textMain,
                                    textOutline: 'none',
                                    fontSize: '12px'
                                }
                            }
                        }
                    },
                    series: [{
                        name: 'Tickets',
                        colorByPoint: true,
                        data: [
                            { name: 'Becados', y: <?php echo $becadosInt; ?> },
                            { name: 'No becados', y: <?php echo $noBecadosInt; ?> }
                        ]
                    }]
                });
            })();
            </script>
        <?php } else { ?>
            <div class="chart-empty">
                <?php if (!$habilitado) { ?>
                    <strong>Turno deshabilitado</strong>
                    <span><?php echo admin_esc($motivo !== '' ? $motivo : 'Este turno se encuentra deshabilitado por el administrador.'); ?></span>
                <?php } else { ?>
                    <strong>Sin tickets vendidos</strong>
                    <span>No se registraron compras de <?php echo admin_esc(utf8_lower($turnoLabel)); ?> para esta fecha.</span>
                <?php } ?>
            </div>
        <?php } ?>
    </article>
<?php
}

/**
 * Renderiza la página unificada y responsiva del resumen diario de ventas (almuerzo y cena).
 */
function renderizar_pagina_resumen_diario()
{
    $rawFecha = isset($_GET['fecha']) ? $_GET['fecha'] : null;
    $conn = get_db_connection();
    $fecha = resolver_fecha_reporte($conn, $rawFecha);
    $resumen = obtener_resumen_ventas($conn, $fecha);
    $conn->close();

    $fechaEsc = admin_esc($fecha);
    $des = $resumen['desayuno'];
    $alm = $resumen['almuerzo'];
    $cen = $resumen['cena'];
    $totalDia = (int) $des['total'] + (int) $alm['total'] + (int) $cen['total'];

    admin_render_header('reportes', 'Panel Administrador - Reportes');
    ?>
    <div class="topbar">
        <form class="fecha-form" method="get" action="">
            <label for="fecha"><strong>Fecha:</strong></label>
            <input type="date" id="fecha" name="fecha" value="<?php echo $fechaEsc; ?>">
            <button type="submit" class="admin-btn">Ver</button>
        </form>
    </div>

    <div class="report-summary-banner">
        <span class="report-summary-title">Resumen de ventas · <?php echo $fechaEsc; ?></span>
        <span class="report-summary-total">Total del día: <?php echo $totalDia; ?> tickets</span>
    </div>

    <script src="js/highcharts.js"></script>

    <div class="charts-grid">
        <?php admin_render_meal_report_card('desayuno', 'DESAYUNO', $des); ?>
        <?php admin_render_meal_report_card('almuerzo', 'ALMUERZO', $alm); ?>
        <?php admin_render_meal_report_card('cena', 'CENA', $cen); ?>
    </div>
    <?php
    admin_render_footer();
}
