<?php
/**
 * Autenticación exclusiva del panel web de Administrador (reportes HTML con Highcharts
 * y gestión de usuarios Alumnos / Secretaría).
 *
 * Solo pueden acceder usuarios con `usu_rol = 'administrador'` en la tabla `usuario`.
 * Alumnos y Secretarías tienen acceso únicamente mediante la app Android.
 */

require_once __DIR__ . '/../db_helper.php';

/**
 * Envía cabeceras HTTP defensivas estándar para todo el panel web de Administración.
 */
function admin_send_security_headers()
{
    if (PHP_SAPI === 'cli' || headers_sent()) {
        return;
    }
    header('X-Frame-Options: DENY');
    header('X-Content-Type-Options: nosniff');
    header('Referrer-Policy: same-origin');
    header("Content-Security-Policy: default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; frame-ancestors 'none'; base-uri 'self'; form-action 'self'");
}

admin_send_security_headers();

$reportes_session_inactivity = 1800; // 30 minutos

if (session_status() === PHP_SESSION_NONE) {
    $scriptDir = str_replace('\\', '/', dirname(isset($_SERVER['SCRIPT_NAME']) ? $_SERVER['SCRIPT_NAME'] : '/'));
    $cookiePath = rtrim($scriptDir, '/') . '/';

    $isHttps = is_https_request();

    session_name('COMEDORADMIN');
    if (PHP_VERSION_ID >= 70300) {
        session_set_cookie_params(array(
            'lifetime' => 0,
            'path' => $cookiePath,
            'domain' => '',
            'secure' => $isHttps,
            'httponly' => true,
            'samesite' => 'Lax',
        ));
    } else {
        session_set_cookie_params(0, $cookiePath, '', $isHttps, true);
        ini_set('session.cookie_samesite', 'Lax');
    }
    ini_set('session.use_strict_mode', '1');
    ini_set('session.gc_maxlifetime', (string) $reportes_session_inactivity);
    session_start();
}

/**
 * Verifica código y clave contra la tabla de usuarios exigiendo rol administrador.
 *
 * @param mysqli $conn
 * @param string $codigo
 * @param string $clave
 * @return array|null Fila del administrador o null si no coincide o no tiene rol administrador.
 */
function reportes_verificar_credenciales($conn, $codigo, $clave)
{
    $rows = fetch_all_prepared(
        $conn,
        "SELECT usu_id, usu_nombre, usu_codigo_dni, usu_contrasena, usu_rol, usu_estado
         FROM usuario
         WHERE usu_codigo_dni = ? AND usu_rol = 'administrador' AND usu_estado = 'activo'
         LIMIT 1",
        's',
        array($codigo)
    );
    if (empty($rows)) {
        return null;
    }

    $row = $rows[0];
    return verify_stored_password($clave, $row['usu_contrasena']) ? $row : null;
}

/**
 * Marca la sesión web actual como autenticada para el administrador dado.
 *
 * @param array $usuario
 */
function reportes_iniciar_sesion($usuario)
{
    session_regenerate_id(true);
    $_SESSION['comedor_auth'] = true;
    $_SESSION['comedor_rol'] = 'administrador';
    $_SESSION['comedor_usu_id'] = (int) $usuario['usu_id'];
    $_SESSION['comedor_usuario'] = (string) $usuario['usu_codigo_dni'];
    $_SESSION['comedor_nombre'] = (string) $usuario['usu_nombre'];
    $_SESSION['comedor_last_activity'] = time();
    unset($_SESSION['comedor_csrf']);
}

/**
 * Verifica que el token CSRF enviado coincida con el token activo de sesión.
 *
 * @param string $enviado
 * @return bool
 */
function reportes_verify_csrf($enviado)
{
    $token = isset($_SESSION['comedor_csrf']) ? (string) $_SESSION['comedor_csrf'] : '';
    return $token !== '' && hash_equals($token, (string) $enviado);
}

/**
 * Genera (o devuelve) el token anti-CSRF del formulario de acceso.
 *
 * @return string
 */
function reportes_csrf_token()
{
    if (empty($_SESSION['comedor_csrf'])) {
        if (function_exists('random_bytes')) {
            $_SESSION['comedor_csrf'] = bin2hex(random_bytes(32));
        } else {
            $_SESSION['comedor_csrf'] = md5(uniqid('comedor', true));
        }
    }
    return (string) $_SESSION['comedor_csrf'];
}

/**
 * Emite las variables CSS compartidas de tema claro/oscuro y el script temprano
 * para aplicar la preferencia guardada en localStorage sin parpadeo visual.
 */
function admin_render_theme_head()
{
    ?>
    <link rel="icon" type="image/svg+xml" href="favicon.svg">
    <link rel="shortcut icon" type="image/svg+xml" href="favicon.svg">
    <script type="text/javascript">
    (function () {
        var stored = null;
        try {
            stored = window.localStorage.getItem('comedor_admin_theme');
        } catch (e) {}
        var prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
        var theme = (stored === 'dark' || stored === 'light') ? stored : (prefersDark ? 'dark' : 'light');
        document.documentElement.setAttribute('data-theme', theme);
    })();
    </script>
    <style type="text/css">
        :root {
            color-scheme: light;
            --bg-page: #f4f8f7;
            --bg-surface: #ffffff;
            --bg-subtle: #f8fbfa;
            --bg-banner: #e6f4f1;
            --bg-pill: #edf5f3;
            --bg-table-head: #f0f6f5;
            --bg-tag: #e6f4f1;
            --text-main: #1d3b36;
            --text-strong: #162b28;
            --text-muted: #546e6a;
            --text-accent: #00574b;
            --text-accent-strong: #004d40;
            --text-danger: #b00020;
            --border-color: #d7e6e3;
            --border-soft: #e1ece9;
            --border-input: #b8d1cc;
            --btn-bg: #00574b;
            --btn-hover: #004d40;
            --btn-secondary-bg: #5c7c76;
            --btn-secondary-hover: #496661;
            --btn-text: #ffffff;
            --alert-ok-bg: #e6f4ea;
            --alert-ok-text: #137333;
            --alert-ok-border: #b7dfc1;
            --alert-err-bg: #fce8e6;
            --alert-err-text: #b00020;
            --alert-err-border: #f5c2be;
            --badge-no-bg: #edf5f3;
            --badge-no-text: #3e5b56;
            --chart-slice-1: #00695c;
            --chart-slice-2: #4db6ac;
            --highcharts-background-color: #ffffff;
            --highcharts-neutral-color-100: #162b28;
            --highcharts-neutral-color-80: #1d3b36;
            --highcharts-neutral-color-60: #546e6a;
            --highcharts-neutral-color-40: #7f9793;
            --highcharts-neutral-color-20: #d7e6e3;
            --highcharts-neutral-color-10: #edf5f3;
            --highcharts-neutral-color-5: #f4f8f7;
            --highcharts-neutral-color-3: #f8fbfa;
            --highcharts-color-0: #00695c;
            --highcharts-color-1: #4db6ac;
        }
        html[data-theme="dark"] {
            color-scheme: dark;
            --bg-page: #0f1716;
            --bg-surface: #162220;
            --bg-subtle: #1c2c29;
            --bg-banner: #13312c;
            --bg-pill: #1f322f;
            --bg-table-head: #1b2a27;
            --bg-tag: #153933;
            --text-main: #d8ebe7;
            --text-strong: #f0faf8;
            --text-muted: #98b5b0;
            --text-accent: #4db6ac;
            --text-accent-strong: #80cbc4;
            --text-danger: #ff8a80;
            --border-color: #29403c;
            --border-soft: #233733;
            --border-input: #36524d;
            --btn-bg: #00796b;
            --btn-hover: #00897b;
            --btn-secondary-bg: #364e4a;
            --btn-secondary-hover: #45635e;
            --btn-text: #ffffff;
            --alert-ok-bg: #123322;
            --alert-ok-text: #81c995;
            --alert-ok-border: #1e5237;
            --alert-err-bg: #3b1818;
            --alert-err-text: #ff9e99;
            --alert-err-border: #662929;
            --badge-no-bg: #223431;
            --badge-no-text: #b7cfca;
            --chart-slice-1: #26a69a;
            --chart-slice-2: #80cbc4;
            --highcharts-background-color: #162220;
            --highcharts-neutral-color-100: #f0faf8;
            --highcharts-neutral-color-80: #d8ebe7;
            --highcharts-neutral-color-60: #98b5b0;
            --highcharts-neutral-color-40: #6f8d88;
            --highcharts-neutral-color-20: #29403c;
            --highcharts-neutral-color-10: #1f322f;
            --highcharts-neutral-color-5: #1c2c29;
            --highcharts-neutral-color-3: #162220;
            --highcharts-color-0: #26a69a;
            --highcharts-color-1: #80cbc4;
        }
        .theme-toggle-btn {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 6px 11px;
            border-radius: 6px;
            border: 1px solid var(--border-input);
            background: var(--bg-pill);
            color: var(--text-accent);
            font-size: 13px;
            font-weight: bold;
            cursor: pointer;
            transition: background-color 0.2s ease, color 0.2s ease, border-color 0.2s ease;
        }
        .theme-toggle-btn:hover {
            border-color: var(--text-accent);
        }
        .admin-logout-btn {
            background: none;
            border: 0;
            color: var(--text-accent);
            font-weight: bold;
            cursor: pointer;
            padding: 0;
            font-size: inherit;
        }
    </style>
    <?php
}

/**
 * Renderiza el botón accesible para alternar entre tema claro y oscuro.
 */
function admin_render_theme_toggle()
{
    ?>
    <button type="button" class="theme-toggle-btn" data-theme-toggle aria-label="Cambiar tema claro u oscuro">
        <span data-theme-icon aria-hidden="true">🌙</span>
        <span data-theme-label>Oscuro</span>
    </button>
    <?php
}

/**
 * Emite el script que sincroniza el botón selector, guarda la preferencia y actualiza Highcharts.
 */
function admin_render_theme_script()
{
    ?>
    <script type="text/javascript">
    (function () {
        function getThemeColors() {
            var styles = window.getComputedStyle(document.documentElement);
            var read = function (name, fallback) {
                var val = styles.getPropertyValue(name);
                return val ? val.trim() : fallback;
            };
            return {
                surface: read('--bg-surface', '#ffffff'),
                borderInput: read('--border-input', '#b8d1cc'),
                textMain: read('--text-main', '#1d3b36'),
                slice1: read('--chart-slice-1', '#00695c'),
                slice2: read('--chart-slice-2', '#4db6ac')
            };
        }

        function syncToggleUi(theme) {
            var buttons = document.querySelectorAll('[data-theme-toggle]');
            var isDark = theme === 'dark';
            for (var i = 0; i < buttons.length; i++) {
                var btn = buttons[i];
                var icon = btn.querySelector('[data-theme-icon]');
                var label = btn.querySelector('[data-theme-label]');
                btn.setAttribute('aria-pressed', isDark ? 'true' : 'false');
                btn.setAttribute('title', isDark ? 'Cambiar a tema claro' : 'Cambiar a tema oscuro');
                if (icon) {
                    icon.textContent = isDark ? '☀️' : '🌙';
                }
                if (label) {
                    label.textContent = isDark ? 'Claro' : 'Oscuro';
                }
            }
        }

        function syncHighcharts() {
            if (!window.Highcharts || !Array.isArray(window.Highcharts.charts)) {
                return;
            }
            var c = getThemeColors();
            for (var i = 0; i < window.Highcharts.charts.length; i++) {
                var chart = window.Highcharts.charts[i];
                if (!chart) {
                    continue;
                }
                chart.update({
                    chart: {
                        backgroundColor: c.surface,
                        plotBackgroundColor: c.surface
                    },
                    colors: [c.slice1, c.slice2],
                    tooltip: {
                        backgroundColor: c.surface,
                        borderColor: c.borderInput,
                        style: { color: c.textMain }
                    },
                    plotOptions: {
                        pie: {
                            borderColor: c.surface,
                            dataLabels: {
                                style: { color: c.textMain }
                            }
                        }
                    }
                }, true, false);
            }
        }

        window.comedorGetChartTheme = getThemeColors;

        function applyTheme(theme) {
            document.documentElement.setAttribute('data-theme', theme);
            try {
                window.localStorage.setItem('comedor_admin_theme', theme);
            } catch (e) {}
            syncToggleUi(theme);
            syncHighcharts();
        }

        document.addEventListener('DOMContentLoaded', function () {
            var initial = document.documentElement.getAttribute('data-theme') || 'light';
            syncToggleUi(initial);
            var buttons = document.querySelectorAll('[data-theme-toggle]');
            for (var i = 0; i < buttons.length; i++) {
                buttons[i].addEventListener('click', function () {
                    var current = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
                    applyTheme(current === 'dark' ? 'light' : 'dark');
                });
            }
        });
    })();
    </script>
    <?php
}

/**
 * Muestra el formulario de acceso y termina la petición.
 *
 * @param string $error
 */
function reportes_mostrar_login($error = '')
{
    if (!headers_sent()) {
        header('Content-Type: text/html; charset=utf-8');
    }
    $token = reportes_csrf_token();
    $errorEscapado = $error !== '' ? htmlspecialchars($error, ENT_QUOTES, 'UTF-8') : '';
    ?>
    <!DOCTYPE HTML>
    <html lang="es">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Panel Administrador — Comedor</title>
        <?php admin_render_theme_head(); ?>
        <style type="text/css">
            body {
                font-family: Arial, sans-serif;
                margin: 24px;
                background: var(--bg-page);
                color: var(--text-main);
                transition: background-color 0.2s ease, color 0.2s ease;
            }
            .login-toolbar { max-width: 380px; margin: 12px auto 0 auto; display: flex; justify-content: flex-end; }
            .login {
                max-width: 380px;
                margin: 14px auto 40px auto;
                padding: 24px;
                background: var(--bg-surface);
                border: 1px solid var(--border-color);
                border-radius: 8px;
            }
            .login h2 { margin-top: 0; color: var(--text-accent); }
            .sub { margin: -8px 0 14px 0; font-size: 13px; color: var(--text-muted); }
            label { display: block; margin-top: 12px; font-weight: bold; }
            input[type=text], input[type=password] {
                width: 100%;
                padding: 8px;
                box-sizing: border-box;
                border: 1px solid var(--border-input);
                border-radius: 4px;
                margin-top: 4px;
                background: var(--bg-surface);
                color: var(--text-main);
            }
            .login-submit {
                margin-top: 18px;
                width: 100%;
                padding: 10px 16px;
                background: var(--btn-bg);
                color: var(--btn-text);
                border: 0;
                border-radius: 4px;
                cursor: pointer;
                font-weight: bold;
            }
            .login-submit:hover { background: var(--btn-hover); }
            .error { color: var(--text-danger); margin-top: 12px; font-weight: bold; }
        </style>
    </head>
    <body>
        <div class="login-toolbar">
            <?php admin_render_theme_toggle(); ?>
        </div>
        <div class="login">
            <h2>Panel Administrador</h2>
            <p class="sub">Acceso web exclusivo para administradores del comedor.</p>
            <form method="post" action="">
                <input type="hidden" name="csrf" value="<?php echo htmlspecialchars($token, ENT_QUOTES, 'UTF-8'); ?>">
                <label for="codigo">Código / DNI de Administrador</label>
                <input type="text" id="codigo" name="codigo" required autocomplete="username">
                <label for="clave">Clave</label>
                <input type="password" id="clave" name="clave" required autocomplete="current-password">
                <button type="submit" class="login-submit">Ingresar</button>
                <?php if ($errorEscapado !== '') { ?>
                    <p class="error"><?php echo $errorEscapado; ?></p>
                <?php } ?>
            </form>
        </div>
        <?php admin_render_theme_script(); ?>
    </body>
    </html>
    <?php
    exit;
}

/**
 * Procesa el envío del formulario y, si no hay sesión válida, muestra el login.
 */
function reportes_require_auth()
{
    global $reportes_session_inactivity;

    $ultima = isset($_SESSION['comedor_last_activity']) ? (int) $_SESSION['comedor_last_activity'] : 0;
    $rol = isset($_SESSION['comedor_rol']) ? (string) $_SESSION['comedor_rol'] : '';
    $usuId = isset($_SESSION['comedor_usu_id']) ? (int) $_SESSION['comedor_usu_id'] : 0;
    if (!empty($_SESSION['comedor_auth']) && $rol === 'administrador'
        && (time() - $ultima) < $reportes_session_inactivity) {
        if ($usuId > 0) {
            $conn = get_db_connection();
            $check = fetch_all_prepared(
                $conn,
                "SELECT usu_id FROM usuario WHERE usu_id = ? AND usu_rol = 'administrador' AND usu_estado = 'activo' LIMIT 1",
                'i',
                array($usuId)
            );
            $conn->close();
            if (!empty($check)) {
                $_SESSION['comedor_last_activity'] = time();
                return;
            }
            $_SESSION = array();
            reportes_mostrar_login('Tu cuenta de administrador no está activa.');
        }
        $_SESSION['comedor_last_activity'] = time();
        return;
    }

    if ($_SERVER['REQUEST_METHOD'] === 'POST'
        && isset($_POST['codigo'], $_POST['clave'], $_POST['csrf'])) {
        $token = isset($_SESSION['comedor_csrf']) ? (string) $_SESSION['comedor_csrf'] : '';
        $enviado = (string) $_POST['csrf'];

        if ($token === '' || !hash_equals($token, $enviado)) {
            reportes_mostrar_login('Sesión inválida. Intente nuevamente.');
        }

        $codigo = trim((string) $_POST['codigo']);
        $clave = (string) $_POST['clave'];
        if ($codigo === '' || $clave === '') {
            reportes_mostrar_login('Ingrese código y clave.');
        }

        if (!rate_limit_check('admin_login', $codigo)) {
            reportes_mostrar_login('Demasiados intentos fallidos. Espere unos minutos.');
        }

        $conn = get_db_connection();
        $usuario = reportes_verificar_credenciales($conn, $codigo, $clave);
        $conn->close();

        if ($usuario === null) {
            rate_limit_record_failure('admin_login', $codigo);
            reportes_mostrar_login('Código o clave incorrectos.');
        }

        rate_limit_clear('admin_login', $codigo);
        reportes_iniciar_sesion($usuario);
        header('Location: index.php');
        exit;
    }

    if (!empty($_SESSION['comedor_auth'])) {
        // Sesión expirada: se limpia para evitar reutilización.
        $_SESSION = array();
    }

    reportes_mostrar_login();
}

/**
 * Renderiza el formulario POST de cierre de sesión protegido contra CSRF.
 */
function reportes_render_logout_link()
{
    $token = htmlspecialchars(reportes_csrf_token(), ENT_QUOTES, 'UTF-8');
    echo '<form method="post" action="logout.php" style="margin:0;">'
        . '<input type="hidden" name="csrf" value="' . $token . '">'
        . '<button type="submit" class="admin-logout-btn">Cerrar sesión</button>'
        . '</form>';
}
