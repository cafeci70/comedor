<?php
/**
 * Panel Web Administrador: gestión de alumnos (becados y no becados), estado activo/inactivo
 * y credenciales sincronizadas en la tabla maestra `usuario`.
 * El saldo monetario es gestionado exclusivamente por Secretaría desde la app móvil.
 */

require_once __DIR__ . '/auth.php';
require_once __DIR__ . '/reporte_helper.php';

reportes_require_auth();

$conn = get_db_connection();
$mensajeError = '';
$mensajeOk = '';
if (isset($_GET['msg'])) {
    if ($_GET['msg'] === 'creado') {
        $mensajeOk = 'Alumno registrado correctamente.';
    } elseif ($_GET['msg'] === 'actualizado') {
        $mensajeOk = 'Datos del alumno actualizados correctamente.';
    } elseif ($_GET['msg'] === 'estado') {
        $mensajeOk = 'Estado del alumno actualizado correctamente.';
    }
}

$editId = isset($_GET['edit']) ? (int) $_GET['edit'] : 0;
$formData = array(
    'alum_id' => 0,
    'usu_id' => 0,
    'alum_nombres' => '',
    'alum_apellido_pa' => '',
    'alum_apellido_ma' => '',
    'alum_codigo' => '',
    'alum_correo' => '',
    'alum_celular' => '',
    'alum_saldo' => '0.00',
    'alum_beca' => 'no',
    'usu_estado' => 'activo',
);

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $csrf = isset($_POST['csrf']) ? (string) $_POST['csrf'] : '';
    $accion = isset($_POST['accion']) ? (string) $_POST['accion'] : '';

    if (!reportes_verify_csrf($csrf)) {
        $mensajeError = 'Sesión de formulario inválida. Recargue la página e intente de nuevo.';
    } elseif ($accion === 'cambiar_estado') {
        $targetId = isset($_POST['alum_id']) ? (int) $_POST['alum_id'] : 0;
        $nuevoEstado = (isset($_POST['nuevo_estado']) && $_POST['nuevo_estado'] === 'inactivo') ? 'inactivo' : 'activo';
        $objetivo = fetch_all_prepared(
            $conn,
            "SELECT a.usu_id
             FROM alumnos a
             INNER JOIN usuario u ON u.usu_id = a.usu_id
             WHERE a.alum_id = ? AND u.usu_rol = 'alumno'
             LIMIT 1",
            'i',
            array($targetId)
        );
        if (empty($objetivo)) {
            $mensajeError = 'El alumno seleccionado no existe.';
        } else {
            execute_prepared(
                $conn,
                "UPDATE usuario SET usu_estado = ? WHERE usu_id = ? AND usu_rol = 'alumno'",
                'si',
                array($nuevoEstado, (int) $objetivo[0]['usu_id'])
            );
            $conn->close();
            header('Location: alumnos.php?msg=estado');
            exit;
        }
    } elseif ($accion === 'generar_codigo_rec') {
        $targetId = isset($_POST['alum_id']) ? (int) $_POST['alum_id'] : 0;
        $objetivo = fetch_all_prepared(
            $conn,
            "SELECT a.usu_id
             FROM alumnos a
             INNER JOIN usuario u ON u.usu_id = a.usu_id
             WHERE a.alum_id = ? AND u.usu_rol = 'alumno'
             LIMIT 1",
            'i',
            array($targetId)
        );
        if (empty($objetivo)) {
            $mensajeError = 'El alumno seleccionado no existe.';
        } else {
            $adminUsuId = isset($_SESSION['comedor_usu_id']) ? (int) $_SESSION['comedor_usu_id'] : null;
            $resOtp = generar_codigo_recuperacion_usuario($conn, (int) $objetivo[0]['usu_id'], $adminUsuId);
            if (empty($resOtp['ok'])) {
                $mensajeError = isset($resOtp['mensaje']) ? (string) $resOtp['mensaje'] : 'No se pudo generar el código temporal.';
            } else {
                admin_store_flash_otp($resOtp);
                $conn->close();
                header('Location: alumnos.php?msg=otp');
                exit;
            }
        }
    } else {
        $formData = array(
            'alum_id' => isset($_POST['alum_id']) ? (int) $_POST['alum_id'] : 0,
            'usu_id' => isset($_POST['usu_id']) ? (int) $_POST['usu_id'] : 0,
            'alum_nombres' => trim((string) (isset($_POST['alum_nombres']) ? $_POST['alum_nombres'] : '')),
            'alum_apellido_pa' => trim((string) (isset($_POST['alum_apellido_pa']) ? $_POST['alum_apellido_pa'] : '')),
            'alum_apellido_ma' => trim((string) (isset($_POST['alum_apellido_ma']) ? $_POST['alum_apellido_ma'] : '')),
            'alum_codigo' => trim((string) (isset($_POST['alum_codigo']) ? $_POST['alum_codigo'] : '')),
            'alum_correo' => trim((string) (isset($_POST['alum_correo']) ? $_POST['alum_correo'] : '')),
            'alum_celular' => trim((string) (isset($_POST['alum_celular']) ? $_POST['alum_celular'] : '')),
            'alum_saldo' => '0.00',
            'alum_beca' => (isset($_POST['alum_beca']) && $_POST['alum_beca'] === 'si') ? 'si' : 'no',
            'usu_estado' => (isset($_POST['usu_estado']) && $_POST['usu_estado'] === 'inactivo') ? 'inactivo' : 'activo',
        );
        $clave = (string) (isset($_POST['alum_pass']) ? $_POST['alum_pass'] : '');

        if ($formData['alum_nombres'] === '' || $formData['alum_apellido_pa'] === '' || $formData['alum_apellido_ma'] === '') {
            $mensajeError = 'Nombres y ambos apellidos son obligatorios.';
        } elseif ($formData['alum_codigo'] === '' || utf8_len($formData['alum_codigo']) > 20 || preg_match('/\s/u', $formData['alum_codigo'])) {
            $mensajeError = 'El código de alumno es obligatorio, sin espacios y de máximo 20 caracteres.';
        } elseif ($formData['alum_correo'] !== '' && !filter_var($formData['alum_correo'], FILTER_VALIDATE_EMAIL)) {
            $mensajeError = 'El correo electrónico no tiene un formato válido.';
        } elseif (utf8_len($formData['alum_celular']) > 11) {
            $mensajeError = 'El celular no puede superar 11 caracteres.';
        } elseif ($accion === 'crear') {
            if ($clave === '') {
                $mensajeError = 'La clave inicial es obligatoria al registrar un alumno.';
            } else {
                $duplicado = fetch_all_prepared(
                    $conn,
                    'SELECT usu_id FROM usuario WHERE usu_codigo_dni = ? LIMIT 1',
                    's',
                    array($formData['alum_codigo'])
                );
                if (!empty($duplicado)) {
                    $mensajeError = 'Ya existe una cuenta registrada con ese código o DNI.';
                } else {
                    $hash = password_hash($clave, PASSWORD_DEFAULT);
                    $apellidos = trim($formData['alum_apellido_pa'] . ' ' . $formData['alum_apellido_ma']);

                    $conn->begin_transaction();
                    try {
                        execute_prepared(
                            $conn,
                            "INSERT INTO usuario (usu_nombre, usu_apellido, usu_celular, usu_codigo_dni, usu_contrasena, usu_correo, usu_rol, usu_estado)
                             VALUES (?, ?, ?, ?, ?, ?, 'alumno', 'activo')",
                            'ssssss',
                            array(
                                $formData['alum_nombres'],
                                $apellidos,
                                $formData['alum_celular'],
                                $formData['alum_codigo'],
                                $hash,
                                $formData['alum_correo'],
                            )
                        );
                        $nuevoUsuId = (int) $conn->insert_id;

                        execute_prepared(
                            $conn,
                            'INSERT INTO alumnos (usu_id, alum_nombres, alum_apellido_pa, alum_apellido_ma, alum_codigo, alum_correo, alum_celular, alum_saldo, alum_beca)
                             VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?)',
                            'isssssss',
                            array(
                                $nuevoUsuId,
                                $formData['alum_nombres'],
                                $formData['alum_apellido_pa'],
                                $formData['alum_apellido_ma'],
                                $formData['alum_codigo'],
                                $formData['alum_correo'],
                                $formData['alum_celular'],
                                $formData['alum_beca'],
                            )
                        );
                        $conn->commit();
                        $conn->close();
                        header('Location: alumnos.php?msg=creado');
                        exit;
                    } catch (Throwable $e) {
                        $conn->rollback();
                        $mensajeError = 'No se pudo registrar el alumno.';
                    }
                }
            }
        } elseif ($accion === 'editar' && $formData['alum_id'] > 0) {
            $objetivo = fetch_all_prepared(
                $conn,
                "SELECT a.alum_id, a.usu_id, a.alum_saldo
                 FROM alumnos a
                 INNER JOIN usuario u ON u.usu_id = a.usu_id
                 WHERE a.alum_id = ? AND u.usu_rol = 'alumno'
                 LIMIT 1",
                'i',
                array($formData['alum_id'])
            );
            if (empty($objetivo)) {
                $mensajeError = 'El alumno seleccionado no existe.';
            } else {
                $usuId = (int) $objetivo[0]['usu_id'];
                $formData['usu_id'] = $usuId;
                $formData['alum_saldo'] = (string) $objetivo[0]['alum_saldo'];

                $duplicado = fetch_all_prepared(
                    $conn,
                    'SELECT usu_id FROM usuario WHERE usu_codigo_dni = ? AND usu_id <> ? LIMIT 1',
                    'si',
                    array($formData['alum_codigo'], $usuId)
                );
                if (!empty($duplicado)) {
                    $mensajeError = 'Otro usuario ya utiliza ese código o DNI.';
                } else {
                    $apellidos = trim($formData['alum_apellido_pa'] . ' ' . $formData['alum_apellido_ma']);
                    $conn->begin_transaction();
                    try {
                        if ($clave !== '') {
                            $hash = password_hash($clave, PASSWORD_DEFAULT);
                            execute_prepared(
                                $conn,
                                "UPDATE usuario
                                 SET usu_nombre = ?, usu_apellido = ?, usu_celular = ?, usu_codigo_dni = ?,
                                     usu_contrasena = ?, usu_correo = ?, usu_estado = ?
                                 WHERE usu_id = ? AND usu_rol = 'alumno'",
                                'sssssssi',
                                array(
                                    $formData['alum_nombres'],
                                    $apellidos,
                                    $formData['alum_celular'],
                                    $formData['alum_codigo'],
                                    $hash,
                                    $formData['alum_correo'],
                                    $formData['usu_estado'],
                                    $usuId,
                                )
                            );
                        } else {
                            execute_prepared(
                                $conn,
                                "UPDATE usuario
                                 SET usu_nombre = ?, usu_apellido = ?, usu_celular = ?, usu_codigo_dni = ?,
                                     usu_correo = ?, usu_estado = ?
                                 WHERE usu_id = ? AND usu_rol = 'alumno'",
                                'ssssssi',
                                array(
                                    $formData['alum_nombres'],
                                    $apellidos,
                                    $formData['alum_celular'],
                                    $formData['alum_codigo'],
                                    $formData['alum_correo'],
                                    $formData['usu_estado'],
                                    $usuId,
                                )
                            );
                        }

                        // El Administrador no modifica alum_saldo; las recargas pertenecen exclusivamente a Secretaría.
                        execute_prepared(
                            $conn,
                            'UPDATE alumnos
                             SET alum_nombres = ?, alum_apellido_pa = ?, alum_apellido_ma = ?, alum_codigo = ?,
                                 alum_correo = ?, alum_celular = ?, alum_beca = ?
                             WHERE alum_id = ?',
                            'sssssssi',
                            array(
                                $formData['alum_nombres'],
                                $formData['alum_apellido_pa'],
                                $formData['alum_apellido_ma'],
                                $formData['alum_codigo'],
                                $formData['alum_correo'],
                                $formData['alum_celular'],
                                $formData['alum_beca'],
                                $formData['alum_id'],
                            )
                        );
                        $conn->commit();
                        $conn->close();
                        header('Location: alumnos.php?msg=actualizado');
                        exit;
                    } catch (Throwable $e) {
                        $conn->rollback();
                        $mensajeError = 'No se pudieron guardar los cambios del alumno.';
                    }
                }
            }
        } else {
            $mensajeError = 'Acción no válida.';
        }
        $editId = $formData['alum_id'];
    }
} elseif ($editId > 0) {
    $rows = fetch_all_prepared(
        $conn,
        'SELECT a.alum_id, a.usu_id, a.alum_nombres, a.alum_apellido_pa, a.alum_apellido_ma,
                a.alum_codigo, a.alum_correo, a.alum_celular, a.alum_saldo, a.alum_beca, u.usu_estado
         FROM alumnos a
         INNER JOIN usuario u ON u.usu_id = a.usu_id
         WHERE a.alum_id = ?
         LIMIT 1',
        'i',
        array($editId)
    );
    if (!empty($rows)) {
        $formData = $rows[0];
        $formData['alum_saldo'] = (string) $formData['alum_saldo'];
    } else {
        $editId = 0;
        $mensajeError = 'El alumno solicitado no existe.';
    }
}

$busqueda = isset($_GET['q']) ? trim((string) $_GET['q']) : '';
$pagParams = resolve_pagination_params(20, 100);
$whereSql = '';
$whereTypes = '';
$whereParams = array();
if ($busqueda !== '') {
    $like = '%' . $busqueda . '%';
    $whereSql = ' WHERE a.alum_codigo LIKE ? OR a.alum_nombres LIKE ? OR a.alum_apellido_pa LIKE ? OR a.alum_apellido_ma LIKE ?';
    $whereTypes = 'ssss';
    $whereParams = array($like, $like, $like, $like);
}
$fromSql = ' FROM alumnos a INNER JOIN usuario u ON u.usu_id = a.usu_id' . $whereSql;
$resultadoPaginado = fetch_paginated_prepared(
    $conn,
    'SELECT COUNT(*) AS total' . $fromSql,
    'SELECT a.alum_id, a.alum_nombres, a.alum_apellido_pa, a.alum_apellido_ma,
            a.alum_codigo, a.alum_correo, a.alum_celular, a.alum_saldo, a.alum_beca, u.usu_estado'
        . $fromSql
        . ' ORDER BY a.alum_id DESC',
    $whereTypes,
    $whereParams,
    $pagParams['page'],
    $pagParams['limit']
);
$alumnos = $resultadoPaginado['items'];
$paginacion = $resultadoPaginado['pagination'];
$conn->close();

$esEdicion = ((int) $formData['alum_id']) > 0;
$csrfToken = reportes_csrf_token();

admin_render_header('alumnos', 'Panel Administrador - Alumnos');
?>

<?php admin_render_flash_otp_banner(); ?>
<?php if ($mensajeOk !== '') { ?>
    <div class="admin-alert admin-alert-ok"><?php echo admin_esc($mensajeOk); ?></div>
<?php } ?>
<?php if ($mensajeError !== '') { ?>
    <div class="admin-alert admin-alert-err"><?php echo admin_esc($mensajeError); ?></div>
<?php } ?>

<section class="admin-card">
    <h2 class="admin-card-title"><?php echo $esEdicion ? 'Editar Alumno' : 'Registrar Alumno'; ?></h2>
    <p class="admin-card-subtitle">
        El alumno inicia sesión en la app Android con su código y clave. Los alumnos nuevos inician con saldo S/ 0 (las recargas las realiza Secretaría).
    </p>
    <form method="post" action="alumnos.php">
        <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
        <input type="hidden" name="accion" value="<?php echo $esEdicion ? 'editar' : 'crear'; ?>">
        <input type="hidden" name="alum_id" value="<?php echo (int) $formData['alum_id']; ?>">
        <input type="hidden" name="usu_id" value="<?php echo (int) $formData['usu_id']; ?>">

        <div class="admin-form-grid">
            <div class="admin-field">
                <label for="alum_codigo">Código o DNI de alumno</label>
                <input class="admin-input" type="text" id="alum_codigo" name="alum_codigo" maxlength="20" required
                       value="<?php echo admin_esc($formData['alum_codigo']); ?>" placeholder="Ej. 202410025">
            </div>
            <div class="admin-field">
                <label for="alum_nombres">Nombres</label>
                <input class="admin-input" type="text" id="alum_nombres" name="alum_nombres" maxlength="100" required
                       value="<?php echo admin_esc($formData['alum_nombres']); ?>">
            </div>
            <div class="admin-field">
                <label for="alum_apellido_pa">Apellido paterno</label>
                <input class="admin-input" type="text" id="alum_apellido_pa" name="alum_apellido_pa" maxlength="150" required
                       value="<?php echo admin_esc($formData['alum_apellido_pa']); ?>">
            </div>
            <div class="admin-field">
                <label for="alum_apellido_ma">Apellido materno</label>
                <input class="admin-input" type="text" id="alum_apellido_ma" name="alum_apellido_ma" maxlength="150" required
                       value="<?php echo admin_esc($formData['alum_apellido_ma']); ?>">
            </div>
            <div class="admin-field">
                <label for="alum_beca">Beca</label>
                <select class="admin-select" id="alum_beca" name="alum_beca">
                    <option value="no"<?php echo $formData['alum_beca'] === 'no' ? ' selected' : ''; ?>>No becado</option>
                    <option value="si"<?php echo $formData['alum_beca'] === 'si' ? ' selected' : ''; ?>>Becado</option>
                </select>
            </div>
            <?php if ($esEdicion) { ?>
                <div class="admin-field">
                    <label for="usu_estado">Estado de cuenta</label>
                    <select class="admin-select" id="usu_estado" name="usu_estado">
                        <option value="activo"<?php echo $formData['usu_estado'] === 'activo' ? ' selected' : ''; ?>>Activo</option>
                        <option value="inactivo"<?php echo $formData['usu_estado'] === 'inactivo' ? ' selected' : ''; ?>>Inactivo</option>
                    </select>
                </div>
                <div class="admin-field">
                    <label>Saldo actual (solo Secretaría)</label>
                    <input class="admin-input" type="text" disabled value="S/ <?php echo admin_esc(format_money_decimal($formData['alum_saldo'])); ?>">
                </div>
            <?php } ?>
            <div class="admin-field">
                <label for="alum_correo">Correo</label>
                <input class="admin-input" type="email" id="alum_correo" name="alum_correo" maxlength="100"
                       value="<?php echo admin_esc($formData['alum_correo']); ?>">
            </div>
            <div class="admin-field">
                <label for="alum_celular">Celular</label>
                <input class="admin-input" type="text" id="alum_celular" name="alum_celular" maxlength="11"
                       value="<?php echo admin_esc($formData['alum_celular']); ?>">
            </div>
            <div class="admin-field">
                <label for="alum_pass"><?php echo $esEdicion ? 'Nueva clave (dejar vacío para mantener)' : 'Clave de acceso (app Android)'; ?></label>
                <input class="admin-input" type="password" id="alum_pass" name="alum_pass" <?php echo $esEdicion ? '' : 'required'; ?>>
            </div>
        </div>

        <div class="admin-actions">
            <button type="submit" class="admin-btn"><?php echo $esEdicion ? 'Guardar cambios' : 'Registrar alumno'; ?></button>
            <?php if ($esEdicion) { ?>
                <a class="admin-btn admin-btn-secondary" href="alumnos.php">Cancelar edición</a>
            <?php } ?>
        </div>
    </form>
</section>

<section class="admin-card">
    <div class="topbar">
        <h2 class="admin-card-title-inline">Listado de Alumnos (<?php echo (int) $paginacion['total']; ?>)</h2>
        <form class="fecha-form" method="get" action="alumnos.php">
            <input class="admin-input" type="text" name="q" value="<?php echo admin_esc($busqueda); ?>" placeholder="Buscar por código o nombre">
            <button type="submit" class="admin-btn">Buscar</button>
            <?php if ($busqueda !== '') { ?>
                <a class="admin-btn admin-btn-secondary" href="alumnos.php">Limpiar</a>
            <?php } ?>
        </form>
    </div>

    <div class="admin-table-wrap">
        <table class="admin-table">
            <thead>
                <tr>
                    <th>Código</th>
                    <th>Alumno</th>
                    <th>Beca</th>
                    <th>Estado</th>
                    <th>Saldo</th>
                    <th>Correo</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <?php if (empty($alumnos)) { ?>
                    <tr><td colspan="7">No se encontraron alumnos.</td></tr>
                <?php } else { ?>
                    <?php foreach ($alumnos as $row) {
                        $estaActivo = $row['usu_estado'] === 'activo';
                        $siguienteEstado = $estaActivo ? 'inactivo' : 'activo';
                        ?>
                        <tr>
                            <td><?php echo admin_esc($row['alum_codigo']); ?></td>
                            <td><?php echo admin_esc($row['alum_nombres'] . ' ' . $row['alum_apellido_pa'] . ' ' . $row['alum_apellido_ma']); ?></td>
                            <td>
                                <?php if ($row['alum_beca'] === 'si') { ?>
                                    <span class="badge badge-si">Becado</span>
                                <?php } else { ?>
                                    <span class="badge badge-no">No becado</span>
                                <?php } ?>
                            </td>
                            <td>
                                <span class="badge <?php echo $estaActivo ? 'badge-si' : 'badge-inactivo'; ?>">
                                    <?php echo $estaActivo ? 'Activo' : 'Inactivo'; ?>
                                </span>
                            </td>
                            <td>S/ <?php echo admin_esc(format_money_decimal($row['alum_saldo'])); ?></td>
                            <td><?php echo admin_esc($row['alum_correo']); ?></td>
                            <td>
                                <div class="admin-inline-actions">
                                    <a href="alumnos.php?edit=<?php echo (int) $row['alum_id']; ?>">Editar</a>
                                    <a href="movimientos.php?q=<?php echo urlencode((string) $row['alum_codigo']); ?>">Saldo</a>
                                    <?php if ($estaActivo) { ?>
                                        <form method="post" action="alumnos.php" style="margin:0;">
                                            <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
                                            <input type="hidden" name="accion" value="generar_codigo_rec">
                                            <input type="hidden" name="alum_id" value="<?php echo (int) $row['alum_id']; ?>">
                                            <button type="submit" class="admin-btn admin-btn-small">Clave temp.</button>
                                        </form>
                                    <?php } ?>
                                    <form method="post" action="alumnos.php" style="margin:0;">
                                        <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
                                        <input type="hidden" name="accion" value="cambiar_estado">
                                        <input type="hidden" name="alum_id" value="<?php echo (int) $row['alum_id']; ?>">
                                        <input type="hidden" name="nuevo_estado" value="<?php echo admin_esc($siguienteEstado); ?>">
                                        <button type="submit" class="admin-btn admin-btn-small <?php echo $estaActivo ? 'admin-btn-secondary' : ''; ?>">
                                            <?php echo $estaActivo ? 'Desactivar' : 'Activar'; ?>
                                        </button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    <?php } ?>
                <?php } ?>
            </tbody>
        </table>
    </div>
    <?php admin_render_pagination('alumnos.php', $paginacion, array('q' => $busqueda)); ?>
</section>

<?php admin_render_footer(); ?>
