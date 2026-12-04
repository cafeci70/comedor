<?php
/**
 * Panel Web Administrador: habilitación/deshabilitación y horarios de atención de los turnos
 * (desayuno, almuerzo y cena) con motivo configurable.
 */

require_once __DIR__ . '/auth.php';
require_once __DIR__ . '/reporte_helper.php';

reportes_require_auth();

$conn = get_db_connection();
$mensajeError = '';
$mensajeOk = isset($_GET['msg']) && $_GET['msg'] === 'actualizado'
    ? 'Configuración de turnos actualizada correctamente.'
    : '';

$etiquetasTurnos = array(
    'desayuno' => 'Desayuno',
    'almuerzo' => 'Almuerzo',
    'cena' => 'Cena',
);

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $csrf = isset($_POST['csrf']) ? (string) $_POST['csrf'] : '';
    $turno = isset($_POST['turno']) ? (string) $_POST['turno'] : '';
    $habilitado = (isset($_POST['habilitado']) && $_POST['habilitado'] === 'no') ? 'no' : 'si';
    $horaInicio = trim((string) (isset($_POST['hora_inicio']) ? $_POST['hora_inicio'] : ''));
    $horaFin = trim((string) (isset($_POST['hora_fin']) ? $_POST['hora_fin'] : ''));
    $rawPrecio = str_replace(',', '.', trim((string) (isset($_POST['precio']) ? $_POST['precio'] : '')));
    $motivo = trim((string) (isset($_POST['motivo']) ? $_POST['motivo'] : ''));

    if (!reportes_verify_csrf($csrf)) {
        $mensajeError = 'Sesión de formulario inválida. Recargue la página e intente de nuevo.';
    } elseif (!isset($etiquetasTurnos[$turno])) {
        $mensajeError = 'El turno indicado no es válido.';
    } elseif (!preg_match('/^\d{2}:\d{2}$/', $horaInicio) || !preg_match('/^\d{2}:\d{2}$/', $horaFin)) {
        $mensajeError = 'Las horas de inicio y fin deben tener formato HH:MM.';
    } elseif ($horaInicio >= $horaFin) {
        $mensajeError = 'La hora de fin debe ser posterior a la hora de inicio.';
    } elseif (!preg_match('/^\d+(?:\.\d{1,2})?$/', $rawPrecio) || (float) $rawPrecio <= 0) {
        $mensajeError = 'El precio debe ser un monto positivo con hasta 2 decimales (ej. 5.00).';
    } elseif (utf8_len($motivo) > 150) {
        $mensajeError = 'El motivo no puede superar los 150 caracteres.';
    } else {
        $precio = round((float) $rawPrecio, 2);
        execute_prepared(
            $conn,
            'INSERT INTO configuracion_turnos (turno, habilitado, hora_inicio, hora_fin, precio, motivo)
             VALUES (?, ?, ?, ?, ?, NULLIF(?, ""))
             ON DUPLICATE KEY UPDATE
               habilitado = VALUES(habilitado),
               hora_inicio = VALUES(hora_inicio),
               hora_fin = VALUES(hora_fin),
               precio = VALUES(precio),
               motivo = VALUES(motivo)',
            'ssssds',
            array($turno, $habilitado, $horaInicio . ':00', $horaFin . ':00', $precio, $motivo)
        );
        $conn->close();
        header('Location: turnos.php?msg=actualizado');
        exit;
    }
}

$turnos = obtener_estado_turnos($conn);
$conn->close();

$csrfToken = reportes_csrf_token();
admin_render_header('turnos', 'Panel Administrador - Turnos y Horarios');
?>

<?php if ($mensajeOk !== '') { ?>
    <div class="admin-alert admin-alert-ok"><?php echo admin_esc($mensajeOk); ?></div>
<?php } ?>
<?php if ($mensajeError !== '') { ?>
    <div class="admin-alert admin-alert-err"><?php echo admin_esc($mensajeError); ?></div>
<?php } ?>

<section class="admin-card">
    <h2 class="admin-card-title">Disponibilidad y Horarios de Atención</h2>
    <p class="admin-card-subtitle" style="font-size:14px;">
        Configura si cada turno atiende y su rango horario oficial. El Validador en puerta solo podrá canjear tickets dentro de
        <code>[hora_inicio, hora_fin]</code>; pasada la hora de fin, los tickets no utilizados pasan a <strong>vencidos</strong> sin reembolso.
    </p>
</section>

<div class="charts-grid">
    <?php foreach ($etiquetasTurnos as $clave => $titulo) {
        $info = $turnos[$clave];
        $activo = !empty($info['habilitado']);
        $motivoActual = (string) $info['motivo'];
        $actualizado = (string) $info['actualizado_en'];
        ?>
        <article class="chart-card">
            <div class="admin-inline-actions" style="justify-content:space-between;">
                <h3 class="meal-name"><?php echo admin_esc($titulo); ?></h3>
                <span class="badge <?php echo $activo ? 'badge-si' : 'badge-inactivo'; ?>">
                    <?php echo $activo ? 'Habilitado' : 'Deshabilitado'; ?>
                </span>
            </div>

            <form method="post" action="turnos.php">
                <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
                <input type="hidden" name="turno" value="<?php echo admin_esc($clave); ?>">

                <div class="admin-field" style="margin-bottom:12px;">
                    <label for="habilitado_<?php echo admin_esc($clave); ?>">Estado del turno</label>
                    <select class="admin-select" id="habilitado_<?php echo admin_esc($clave); ?>" name="habilitado">
                        <option value="si"<?php echo $activo ? ' selected' : ''; ?>>Habilitado (atención normal)</option>
                        <option value="no"<?php echo !$activo ? ' selected' : ''; ?>>Deshabilitado (sin atención)</option>
                    </select>
                </div>

                <div class="admin-form-grid" style="grid-template-columns:repeat(3, minmax(90px, 1fr));margin-bottom:12px;">
                    <div class="admin-field">
                        <label for="hora_inicio_<?php echo admin_esc($clave); ?>">Hora inicio</label>
                        <input class="admin-input" type="time" id="hora_inicio_<?php echo admin_esc($clave); ?>" name="hora_inicio" required
                               value="<?php echo admin_esc($info['hora_inicio']); ?>">
                    </div>
                    <div class="admin-field">
                        <label for="hora_fin_<?php echo admin_esc($clave); ?>">Hora fin</label>
                        <input class="admin-input" type="time" id="hora_fin_<?php echo admin_esc($clave); ?>" name="hora_fin" required
                               value="<?php echo admin_esc($info['hora_fin']); ?>">
                    </div>
                    <div class="admin-field">
                        <label for="precio_<?php echo admin_esc($clave); ?>">Precio (S/)</label>
                        <input class="admin-input" type="number" step="0.01" min="0.10" max="999.99"
                               id="precio_<?php echo admin_esc($clave); ?>" name="precio" required
                               value="<?php echo admin_esc($info['precio']); ?>">
                    </div>
                </div>

                <div class="admin-field" style="margin-bottom:12px;">
                    <label for="motivo_<?php echo admin_esc($clave); ?>">Motivo si está deshabilitado (opcional)</label>
                    <input class="admin-input" type="text" id="motivo_<?php echo admin_esc($clave); ?>" name="motivo"
                           maxlength="150" value="<?php echo admin_esc($motivoActual); ?>"
                           placeholder="Ej. Sin atención en este turno">
                </div>

                <?php if ($actualizado !== '') { ?>
                    <p class="admin-helper-note">
                        Última actualización: <?php echo admin_esc($actualizado); ?>
                    </p>
                <?php } ?>

                <button type="submit" class="admin-btn">Guardar <?php echo admin_esc(utf8_lower($titulo)); ?></button>
            </form>
        </article>
    <?php } ?>
</div>

<?php admin_render_footer(); ?>
