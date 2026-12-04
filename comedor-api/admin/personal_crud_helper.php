<?php
/**
 * Helper CRUD parametrizado para cuentas operativas en el Panel Administrador
 * ('secretaria' y 'validador'), evitando duplicación de formularios y consultas.
 */

require_once __DIR__ . '/auth.php';
require_once __DIR__ . '/reporte_helper.php';

/**
 * Renderiza y procesa el CRUD completo de personal operativo según rol.
 *
 * @param string $role 'secretaria' o 'validador'
 * @param string $activeTab Pestaña activa en barra de navegación
 * @param string $pageTitle Título HTML
 * @param string $scriptName Nombre del script destino (ej. 'secretarias.php' o 'validadores.php')
 * @param array $labels Etiquetas de interfaz ('singular', 'plural', 'subtitulo', 'placeholder_dni')
 */
function admin_ejecutar_crud_personal($role, $activeTab, $pageTitle, $scriptName, $labels)
{
    reportes_require_auth();

    $conn = get_db_connection();
    $mensajeError = '';
    $mensajeOk = '';
    if (isset($_GET['msg'])) {
        if ($_GET['msg'] === 'creado') {
            $mensajeOk = 'Cuenta de ' . $labels['singular'] . ' registrada correctamente.';
        } elseif ($_GET['msg'] === 'actualizado') {
            $mensajeOk = 'Cuenta de ' . $labels['singular'] . ' actualizada correctamente.';
        } elseif ($_GET['msg'] === 'estado') {
            $mensajeOk = 'Estado de la cuenta actualizado correctamente.';
        }
    }

    $editId = isset($_GET['edit']) ? (int) $_GET['edit'] : 0;
    $formData = array(
        'usu_id' => 0,
        'usu_nombre' => '',
        'usu_apellido' => '',
        'usu_direccion' => '',
        'usu_celular' => '',
        'usu_codigo_dni' => '',
        'usu_correo' => '',
        'usu_estado' => 'activo',
    );

    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        $csrf = isset($_POST['csrf']) ? (string) $_POST['csrf'] : '';
        $accion = isset($_POST['accion']) ? (string) $_POST['accion'] : '';

        if (!reportes_verify_csrf($csrf)) {
            $mensajeError = 'Sesión de formulario inválida. Recargue la página e intente de nuevo.';
        } elseif ($accion === 'cambiar_estado') {
            $targetId = isset($_POST['usu_id']) ? (int) $_POST['usu_id'] : 0;
            $nuevoEstado = (isset($_POST['nuevo_estado']) && $_POST['nuevo_estado'] === 'inactivo') ? 'inactivo' : 'activo';
            $objetivo = fetch_all_prepared(
                $conn,
                'SELECT usu_id FROM usuario WHERE usu_id = ? AND usu_rol = ? LIMIT 1',
                'is',
                array($targetId, $role)
            );
            if (empty($objetivo)) {
                $mensajeError = 'La cuenta seleccionada no existe.';
            } else {
                execute_prepared(
                    $conn,
                    'UPDATE usuario SET usu_estado = ? WHERE usu_id = ? AND usu_rol = ?',
                    'sis',
                    array($nuevoEstado, $targetId, $role)
                );
                $conn->close();
                header('Location: ' . $scriptName . '?msg=estado');
                exit;
            }
        } elseif ($accion === 'generar_codigo_rec') {
            $targetId = isset($_POST['usu_id']) ? (int) $_POST['usu_id'] : 0;
            $objetivo = fetch_all_prepared(
                $conn,
                'SELECT usu_id FROM usuario WHERE usu_id = ? AND usu_rol = ? LIMIT 1',
                'is',
                array($targetId, $role)
            );
            if (empty($objetivo)) {
                $mensajeError = 'La cuenta seleccionada no existe.';
            } else {
                $adminUsuId = isset($_SESSION['comedor_usu_id']) ? (int) $_SESSION['comedor_usu_id'] : null;
                $resOtp = generar_codigo_recuperacion_usuario($conn, $targetId, $adminUsuId);
                if (empty($resOtp['ok'])) {
                    $mensajeError = isset($resOtp['mensaje']) ? (string) $resOtp['mensaje'] : 'No se pudo generar el código temporal.';
                } else {
                    admin_store_flash_otp($resOtp);
                    $conn->close();
                    header('Location: ' . $scriptName . '?msg=otp');
                    exit;
                }
            }
        } else {
            $formData = array(
                'usu_id' => isset($_POST['usu_id']) ? (int) $_POST['usu_id'] : 0,
                'usu_nombre' => trim((string) (isset($_POST['usu_nombre']) ? $_POST['usu_nombre'] : '')),
                'usu_apellido' => trim((string) (isset($_POST['usu_apellido']) ? $_POST['usu_apellido'] : '')),
                'usu_direccion' => trim((string) (isset($_POST['usu_direccion']) ? $_POST['usu_direccion'] : '')),
                'usu_celular' => trim((string) (isset($_POST['usu_celular']) ? $_POST['usu_celular'] : '')),
                'usu_codigo_dni' => trim((string) (isset($_POST['usu_codigo_dni']) ? $_POST['usu_codigo_dni'] : '')),
                'usu_correo' => trim((string) (isset($_POST['usu_correo']) ? $_POST['usu_correo'] : '')),
                'usu_estado' => (isset($_POST['usu_estado']) && $_POST['usu_estado'] === 'inactivo') ? 'inactivo' : 'activo',
            );
            $clave = (string) (isset($_POST['usu_contrasena']) ? $_POST['usu_contrasena'] : '');

            if ($formData['usu_nombre'] === '' || $formData['usu_apellido'] === '') {
                $mensajeError = 'Nombre y apellido son obligatorios.';
            } elseif ($formData['usu_codigo_dni'] === '' || utf8_len($formData['usu_codigo_dni']) > 20 || preg_match('/\s/u', $formData['usu_codigo_dni'])) {
                $mensajeError = 'El DNI o código es obligatorio, sin espacios y de máximo 20 caracteres.';
            } elseif ($formData['usu_correo'] !== '' && !filter_var($formData['usu_correo'], FILTER_VALIDATE_EMAIL)) {
                $mensajeError = 'El correo electrónico no tiene un formato válido.';
            } elseif (utf8_len($formData['usu_celular']) > 11) {
                $mensajeError = 'El celular no puede superar 11 caracteres.';
            } elseif ($accion === 'crear') {
                if ($clave === '') {
                    $mensajeError = 'La clave inicial es obligatoria.';
                } else {
                    $existentes = fetch_all_prepared(
                        $conn,
                        'SELECT usu_id FROM usuario WHERE usu_codigo_dni = ? LIMIT 1',
                        's',
                        array($formData['usu_codigo_dni'])
                    );
                    if (!empty($existentes)) {
                        $mensajeError = 'Ya existe una cuenta registrada con ese código o DNI.';
                    } else {
                        $hash = password_hash($clave, PASSWORD_DEFAULT);
                        execute_prepared(
                            $conn,
                            "INSERT INTO usuario (usu_nombre, usu_apellido, usu_direccion, usu_celular, usu_codigo_dni, usu_contrasena, usu_correo, usu_rol, usu_estado)
                             VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'activo')",
                            'ssssssss',
                            array(
                                $formData['usu_nombre'],
                                $formData['usu_apellido'],
                                $formData['usu_direccion'],
                                $formData['usu_celular'],
                                $formData['usu_codigo_dni'],
                                $hash,
                                $formData['usu_correo'],
                                $role,
                            )
                        );
                        $conn->close();
                        header('Location: ' . $scriptName . '?msg=creado');
                        exit;
                    }
                }
            } elseif ($accion === 'editar' && $formData['usu_id'] > 0) {
                $objetivo = fetch_all_prepared(
                    $conn,
                    'SELECT usu_id FROM usuario WHERE usu_id = ? AND usu_rol = ? LIMIT 1',
                    'is',
                    array($formData['usu_id'], $role)
                );
                if (empty($objetivo)) {
                    $mensajeError = 'La cuenta seleccionada no existe.';
                } else {
                    $duplicado = fetch_all_prepared(
                        $conn,
                        'SELECT usu_id FROM usuario WHERE usu_codigo_dni = ? AND usu_id <> ? LIMIT 1',
                        'si',
                        array($formData['usu_codigo_dni'], $formData['usu_id'])
                    );
                    if (!empty($duplicado)) {
                        $mensajeError = 'Otro usuario ya utiliza ese código o DNI.';
                    } else {
                        if ($clave !== '') {
                            $hash = password_hash($clave, PASSWORD_DEFAULT);
                            execute_prepared(
                                $conn,
                                'UPDATE usuario
                                 SET usu_nombre = ?, usu_apellido = ?, usu_direccion = ?, usu_celular = ?,
                                     usu_codigo_dni = ?, usu_contrasena = ?, usu_correo = ?, usu_estado = ?
                                 WHERE usu_id = ? AND usu_rol = ?',
                                'ssssssssis',
                                array(
                                    $formData['usu_nombre'],
                                    $formData['usu_apellido'],
                                    $formData['usu_direccion'],
                                    $formData['usu_celular'],
                                    $formData['usu_codigo_dni'],
                                    $hash,
                                    $formData['usu_correo'],
                                    $formData['usu_estado'],
                                    $formData['usu_id'],
                                    $role,
                                )
                            );
                        } else {
                            execute_prepared(
                                $conn,
                                'UPDATE usuario
                                 SET usu_nombre = ?, usu_apellido = ?, usu_direccion = ?, usu_celular = ?,
                                     usu_codigo_dni = ?, usu_correo = ?, usu_estado = ?
                                 WHERE usu_id = ? AND usu_rol = ?',
                                'sssssssis',
                                array(
                                    $formData['usu_nombre'],
                                    $formData['usu_apellido'],
                                    $formData['usu_direccion'],
                                    $formData['usu_celular'],
                                    $formData['usu_codigo_dni'],
                                    $formData['usu_correo'],
                                    $formData['usu_estado'],
                                    $formData['usu_id'],
                                    $role,
                                )
                            );
                        }
                        $conn->close();
                        header('Location: ' . $scriptName . '?msg=actualizado');
                        exit;
                    }
                }
            } else {
                $mensajeError = 'Acción no válida.';
            }
            $editId = $formData['usu_id'];
        }
    } elseif ($editId > 0) {
        $rows = fetch_all_prepared(
            $conn,
            'SELECT usu_id, usu_nombre, usu_apellido, usu_direccion, usu_celular, usu_codigo_dni, usu_correo, usu_estado
             FROM usuario
             WHERE usu_id = ? AND usu_rol = ?
             LIMIT 1',
            'is',
            array($editId, $role)
        );
        if (!empty($rows)) {
            $formData = $rows[0];
        } else {
            $editId = 0;
            $mensajeError = 'La cuenta solicitada no existe.';
        }
    }

    $busqueda = isset($_GET['q']) ? trim((string) $_GET['q']) : '';
    $pagParams = resolve_pagination_params(20, 100);
    $whereSql = ' WHERE usu_rol = ?';
    $whereTypes = 's';
    $whereParams = array($role);
    if ($busqueda !== '') {
        $like = '%' . $busqueda . '%';
        $whereSql .= ' AND (usu_codigo_dni LIKE ? OR usu_nombre LIKE ? OR usu_apellido LIKE ?)';
        $whereTypes .= 'sss';
        $whereParams[] = $like;
        $whereParams[] = $like;
        $whereParams[] = $like;
    }

    $resultadoPaginado = fetch_paginated_prepared(
        $conn,
        'SELECT COUNT(*) AS total FROM usuario' . $whereSql,
        'SELECT usu_id, usu_nombre, usu_apellido, usu_direccion, usu_celular, usu_codigo_dni, usu_correo, usu_estado
         FROM usuario' . $whereSql . ' ORDER BY usu_id DESC',
        $whereTypes,
        $whereParams,
        $pagParams['page'],
        $pagParams['limit']
    );
    $lista = $resultadoPaginado['items'];
    $paginacion = $resultadoPaginado['pagination'];
    $conn->close();

    $esEdicion = ((int) $formData['usu_id']) > 0;
    $csrfToken = reportes_csrf_token();

    admin_render_header($activeTab, $pageTitle);
    ?>

    <?php admin_render_flash_otp_banner(); ?>
    <?php if ($mensajeOk !== '') { ?>
        <div class="admin-alert admin-alert-ok"><?php echo admin_esc($mensajeOk); ?></div>
    <?php } ?>
    <?php if ($mensajeError !== '') { ?>
        <div class="admin-alert admin-alert-err"><?php echo admin_esc($mensajeError); ?></div>
    <?php } ?>

    <section class="admin-card">
        <h2 class="admin-card-title">
            <?php echo admin_esc($esEdicion ? 'Editar Cuenta de ' . $labels['singular'] : 'Registrar Cuenta de ' . $labels['singular']); ?>
        </h2>
        <p class="admin-card-subtitle"><?php echo admin_esc($labels['subtitulo']); ?></p>
        <form method="post" action="<?php echo admin_esc($scriptName); ?>">
            <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
            <input type="hidden" name="accion" value="<?php echo $esEdicion ? 'editar' : 'crear'; ?>">
            <input type="hidden" name="usu_id" value="<?php echo (int) $formData['usu_id']; ?>">

            <div class="admin-form-grid">
                <div class="admin-field">
                    <label for="usu_codigo_dni">DNI o código de acceso</label>
                    <input class="admin-input" type="text" id="usu_codigo_dni" name="usu_codigo_dni" maxlength="20" required
                           value="<?php echo admin_esc($formData['usu_codigo_dni']); ?>" placeholder="<?php echo admin_esc($labels['placeholder_dni']); ?>">
                </div>
                <div class="admin-field">
                    <label for="usu_nombre">Nombre</label>
                    <input class="admin-input" type="text" id="usu_nombre" name="usu_nombre" maxlength="100" required
                           value="<?php echo admin_esc($formData['usu_nombre']); ?>">
                </div>
                <div class="admin-field">
                    <label for="usu_apellido">Apellidos</label>
                    <input class="admin-input" type="text" id="usu_apellido" name="usu_apellido" maxlength="150" required
                           value="<?php echo admin_esc($formData['usu_apellido']); ?>">
                </div>
                <div class="admin-field">
                    <label for="usu_direccion">Ubicación / Dirección</label>
                    <input class="admin-input" type="text" id="usu_direccion" name="usu_direccion" maxlength="150"
                           value="<?php echo admin_esc($formData['usu_direccion']); ?>">
                </div>
                <div class="admin-field">
                    <label for="usu_celular">Celular</label>
                    <input class="admin-input" type="text" id="usu_celular" name="usu_celular" maxlength="11"
                           value="<?php echo admin_esc($formData['usu_celular']); ?>">
                </div>
                <div class="admin-field">
                    <label for="usu_correo">Correo</label>
                    <input class="admin-input" type="email" id="usu_correo" name="usu_correo" maxlength="100"
                           value="<?php echo admin_esc($formData['usu_correo']); ?>">
                </div>
                <?php if ($esEdicion) { ?>
                    <div class="admin-field">
                        <label for="usu_estado">Estado de cuenta</label>
                        <select class="admin-select" id="usu_estado" name="usu_estado">
                            <option value="activo"<?php echo $formData['usu_estado'] === 'activo' ? ' selected' : ''; ?>>Activo</option>
                            <option value="inactivo"<?php echo $formData['usu_estado'] === 'inactivo' ? ' selected' : ''; ?>>Inactivo</option>
                        </select>
                    </div>
                <?php } ?>
                <div class="admin-field">
                    <label for="usu_contrasena"><?php echo $esEdicion ? 'Nueva clave (dejar vacío para mantener)' : 'Clave de acceso (app Android)'; ?></label>
                    <input class="admin-input" type="password" id="usu_contrasena" name="usu_contrasena" <?php echo $esEdicion ? '' : 'required'; ?>>
                </div>
            </div>

            <div class="admin-actions">
                <button type="submit" class="admin-btn"><?php echo $esEdicion ? 'Guardar cambios' : 'Registrar cuenta'; ?></button>
                <?php if ($esEdicion) { ?>
                    <a class="admin-btn admin-btn-secondary" href="<?php echo admin_esc($scriptName); ?>">Cancelar edición</a>
                <?php } ?>
            </div>
        </form>
    </section>

    <section class="admin-card">
        <div class="topbar">
            <h2 class="admin-card-title-inline"><?php echo admin_esc($labels['plural']); ?> (<?php echo (int) $paginacion['total']; ?>)</h2>
            <form class="fecha-form" method="get" action="<?php echo admin_esc($scriptName); ?>">
                <input class="admin-input" type="text" name="q" value="<?php echo admin_esc($busqueda); ?>" placeholder="Buscar por DNI o nombre">
                <button type="submit" class="admin-btn">Buscar</button>
                <?php if ($busqueda !== '') { ?>
                    <a class="admin-btn admin-btn-secondary" href="<?php echo admin_esc($scriptName); ?>">Limpiar</a>
                <?php } ?>
            </form>
        </div>
        <div class="admin-table-wrap">
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>DNI / Código</th>
                        <th>Nombre completo</th>
                        <th>Estado</th>
                        <th>Celular</th>
                        <th>Correo</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <?php if (empty($lista)) { ?>
                        <tr><td colspan="6">No hay cuentas registradas.</td></tr>
                    <?php } else { ?>
                        <?php foreach ($lista as $row) {
                            $estaActivo = $row['usu_estado'] === 'activo';
                            $siguienteEstado = $estaActivo ? 'inactivo' : 'activo';
                            ?>
                            <tr>
                                <td><?php echo admin_esc($row['usu_codigo_dni']); ?></td>
                                <td><?php echo admin_esc($row['usu_nombre'] . ' ' . $row['usu_apellido']); ?></td>
                                <td>
                                    <span class="badge <?php echo $estaActivo ? 'badge-si' : 'badge-inactivo'; ?>">
                                        <?php echo $estaActivo ? 'Activo' : 'Inactivo'; ?>
                                    </span>
                                </td>
                                <td><?php echo admin_esc($row['usu_celular']); ?></td>
                                <td><?php echo admin_esc($row['usu_correo']); ?></td>
                                <td>
                                    <div class="admin-inline-actions">
                                        <a href="<?php echo admin_esc($scriptName . '?edit=' . (int) $row['usu_id']); ?>">Editar</a>
                                        <?php if ($estaActivo) { ?>
                                            <form method="post" action="<?php echo admin_esc($scriptName); ?>" style="margin:0;">
                                                <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
                                                <input type="hidden" name="accion" value="generar_codigo_rec">
                                                <input type="hidden" name="usu_id" value="<?php echo (int) $row['usu_id']; ?>">
                                                <button type="submit" class="admin-btn admin-btn-small">Clave temp.</button>
                                            </form>
                                        <?php } ?>
                                        <form method="post" action="<?php echo admin_esc($scriptName); ?>" style="margin:0;">
                                            <input type="hidden" name="csrf" value="<?php echo admin_esc($csrfToken); ?>">
                                            <input type="hidden" name="accion" value="cambiar_estado">
                                            <input type="hidden" name="usu_id" value="<?php echo (int) $row['usu_id']; ?>">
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
        <?php admin_render_pagination($scriptName, $paginacion, array('q' => $busqueda)); ?>
    </section>

    <?php
    admin_render_footer();
}
