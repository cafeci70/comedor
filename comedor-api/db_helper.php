<?php
require_once __DIR__ . '/conexion.php';

/**
 * Funciones compartidas para respuestas JSON, validación de entrada, autenticación,
 * limitación de intentos (rate limiting) y ejecución de consultas SQL preparadas.
 */

@ini_set('default_charset', 'UTF-8');
if (function_exists('mb_internal_encoding')) {
    @mb_internal_encoding('UTF-8');
}

$appTimezone = getenv('APP_TIMEZONE');
if ($appTimezone === false || trim($appTimezone) === '') {
    $appTimezone = 'America/Lima';
}
@date_default_timezone_set($appTimezone);

/**
 * Devuelve true si la petición actual llegó por HTTPS (directamente o mediante proxy).
 *
 * @return bool
 */
function is_https_request()
{
    return (!empty($_SERVER['HTTPS']) && strtolower((string) $_SERVER['HTTPS']) !== 'off')
        || (isset($_SERVER['HTTP_X_FORWARDED_PROTO'])
            && strtolower((string) $_SERVER['HTTP_X_FORWARDED_PROTO']) === 'https');
}

/**
 * Resuelve la ruta base URL de la carpeta comedor-api para las cookies de sesión.
 *
 * @return string
 */
function api_cookie_path()
{
    $scriptName = str_replace('\\', '/', isset($_SERVER['SCRIPT_NAME']) ? $_SERVER['SCRIPT_NAME'] : '/');
    $apiRoot = realpath(__DIR__);
    $scriptFile = isset($_SERVER['SCRIPT_FILENAME']) ? realpath($_SERVER['SCRIPT_FILENAME']) : false;

    if ($apiRoot !== false && $scriptFile !== false) {
        $apiRootNorm = rtrim(str_replace('\\', '/', $apiRoot), '/');
        $scriptDirNorm = rtrim(str_replace('\\', '/', dirname($scriptFile)), '/');
        if (strpos($scriptDirNorm, $apiRootNorm) === 0) {
            $rel = str_replace('\\', '/', substr($scriptDirNorm, strlen($apiRootNorm)));
            $urlDir = rtrim(str_replace('\\', '/', dirname($scriptName)), '/');
            if ($rel !== '' && substr($urlDir, -strlen($rel)) === $rel) {
                $base = substr($urlDir, 0, strlen($urlDir) - strlen($rel));
                return ($base === '' ? '' : $base) . '/';
            }
            return ($urlDir === '' ? '' : $urlDir) . '/';
        }
    }

    $pos = strpos($scriptName, '/comedor-api/');
    if ($pos !== false) {
        return substr($scriptName, 0, $pos + strlen('/comedor-api/'));
    }
    return '/';
}

/**
 * Inicia la sesión PHP de la API restringida a la ruta raíz de comedor-api.
 */
function api_start_session()
{
    if (session_status() === PHP_SESSION_NONE) {
        $inactivity = 1800;
        $cookiePath = api_cookie_path();
        $isHttps = is_https_request();

        session_name('COMEDORAPI');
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
        ini_set('session.gc_maxlifetime', (string) $inactivity);
        session_start();
    }
}

/**
 * Guarda el estado del usuario autenticado en la sesión de la API y regenera el ID.
 *
 * @param string $role 'alumno' o 'secretaria'
 * @param int $userId ID específico del perfil ('alum_id' o 'usu_id')
 * @param string $userCode Código o DNI del usuario
 * @param int|null $usuId ID maestro en tabla usuario
 */
function api_login_session($role, $userId, $userCode, $usuId = null)
{
    api_start_session();
    session_regenerate_id(true);
    $_SESSION['api_auth'] = true;
    $_SESSION['api_role'] = (string) $role;
    $_SESSION['api_user_id'] = (int) $userId;
    $_SESSION['api_usu_id'] = $usuId !== null ? (int) $usuId : (int) $userId;
    $_SESSION['api_user_code'] = (string) $userCode;
    $_SESSION['api_last_activity'] = time();
}

/**
 * Destruye la sesión actual de la API y expira su cookie.
 */
function api_logout_session()
{
    api_start_session();
    $_SESSION = array();

    if (ini_get('session.use_cookies')) {
        $params = session_get_cookie_params();
        setcookie(
            session_name(),
            '',
            time() - 42000,
            $params['path'],
            $params['domain'],
            $params['secure'],
            $params['httponly']
        );
    }

    session_destroy();
}

/**
 * Verifica que la petición tenga una sesión activa con uno de los roles permitidos.
 *
 * @param string|array $allowedRoles
 * @return array Datos de la sesión
 */
function require_api_role($allowedRoles)
{
    api_start_session();

    $inactivity = 1800;
    $lastActivity = isset($_SESSION['api_last_activity']) ? (int) $_SESSION['api_last_activity'] : 0;
    if (empty($_SESSION['api_auth']) || (time() - $lastActivity) >= $inactivity) {
        api_logout_session();
        send_json_error('Sesión no iniciada o expirada', 401);
    }

    $_SESSION['api_last_activity'] = time();

    $roles = is_array($allowedRoles) ? $allowedRoles : array($allowedRoles);
    $currentRole = isset($_SESSION['api_role']) ? (string) $_SESSION['api_role'] : '';
    if (!in_array($currentRole, $roles, true)) {
        send_json_error('No tiene permisos para realizar esta operación', 403);
    }

    // Verifica en base de datos que la cuenta siga activa y conserve su rol.
    $usuId = isset($_SESSION['api_usu_id']) ? (int) $_SESSION['api_usu_id'] : 0;
    if ($usuId > 0) {
        $conn = get_db_connection();
        $rows = fetch_all_prepared(
            $conn,
            'SELECT usu_rol, usu_estado FROM usuario WHERE usu_id = ? LIMIT 1',
            'i',
            array($usuId)
        );
        $conn->close();
        if (empty($rows) || $rows[0]['usu_estado'] !== 'activo' || $rows[0]['usu_rol'] !== $currentRole) {
            api_logout_session();
            send_json_error('Cuenta deshabilitada o sesión inválida', 401);
        }
    }

    return $_SESSION;
}

/**
 * Verifica una contraseña en texto plano frente a un hash password_hash() o texto plano heredado.
 *
 * @param string $plain
 * @param string $stored
 * @return bool
 */
function verify_stored_password($plain, $stored)
{
    $plainStr = (string) $plain;
    $storedStr = (string) $stored;
    if ($plainStr === '' || $storedStr === '') {
        return false;
    }
    $info = password_get_info($storedStr);
    if (!empty($info['algo'])) {
        return password_verify($plainStr, $storedStr);
    }
    return hash_equals($storedStr, $plainStr);
}

/**
 * Devuelve el identificador del cliente usado para limitar intentos fallidos.
 *
 * @return string
 */
function rate_limit_client_ip()
{
    return isset($_SERVER['REMOTE_ADDR']) ? (string) $_SERVER['REMOTE_ADDR'] : 'unknown';
}

/**
 * Construye la ruta de almacenamiento para el registro de intentos fallidos.
 *
 * @param string $scope
 * @param string $identifier
 * @return string
 */
function rate_limit_file_path($scope, $identifier)
{
    $key = hash('sha256', $scope . '|' . rate_limit_client_ip() . '|' . $identifier);
    return rtrim(sys_get_temp_dir(), '/\\') . DIRECTORY_SEPARATOR . 'comedor_rl_' . $key . '.json';
}

/**
 * Comprueba si un identificador sigue dentro del límite de intentos fallidos permitidos.
 *
 * @param string $scope
 * @param string $identifier
 * @param int $maxAttempts
 * @param int $windowSeconds
 * @return bool
 */
function rate_limit_check($scope, $identifier, $maxAttempts = 10, $windowSeconds = 300)
{
    $path = rate_limit_file_path($scope, $identifier);
    if (!is_file($path)) {
        return true;
    }
    $raw = @file_get_contents($path);
    if ($raw === false) {
        return true;
    }
    $data = json_decode($raw, true);
    if (!is_array($data) || !isset($data['attempts'], $data['first_at'])) {
        return true;
    }
    if ((time() - (int) $data['first_at']) >= $windowSeconds) {
        @unlink($path);
        return true;
    }
    return ((int) $data['attempts']) < $maxAttempts;
}

/**
 * Registra un intento fallido de autenticación en el archivo de control temporal.
 *
 * @param string $scope
 * @param string $identifier
 * @param int $windowSeconds
 */
function rate_limit_record_failure($scope, $identifier, $windowSeconds = 300)
{
    $path = rate_limit_file_path($scope, $identifier);
    $fp = @fopen($path, 'c+');
    if (!$fp) {
        return;
    }
    if (@flock($fp, LOCK_EX)) {
        $raw = stream_get_contents($fp);
        $data = is_string($raw) && $raw !== '' ? json_decode($raw, true) : null;
        $now = time();

        if (!is_array($data) || !isset($data['attempts'], $data['first_at']) || ($now - (int) $data['first_at']) >= $windowSeconds) {
            $data = array('attempts' => 1, 'first_at' => $now);
        } else {
            $data['attempts'] = (int) $data['attempts'] + 1;
        }

        ftruncate($fp, 0);
        rewind($fp);
        fwrite($fp, json_encode($data, JSON_UNESCAPED_UNICODE));
        fflush($fp);
        flock($fp, LOCK_UN);
    }
    fclose($fp);
}

/**
 * Limpia los intentos fallidos registrados tras una autenticación exitosa.
 *
 * @param string $scope
 * @param string $identifier
 */
function rate_limit_clear($scope, $identifier)
{
    $path = rate_limit_file_path($scope, $identifier);
    if (is_file($path)) {
        @unlink($path);
    }
}

/**
 * Exige un método HTTP específico (por ejemplo, POST).
 *
 * @param string $method
 */
function require_http_method($method)
{
    $actual = isset($_SERVER['REQUEST_METHOD']) ? strtoupper((string) $_SERVER['REQUEST_METHOD']) : '';
    if ($actual !== strtoupper($method)) {
        send_json_error('Método HTTP no permitido', 405);
    }
}

/**
 * Abre una conexión mysqli validada o finaliza con una respuesta JSON 500.
 *
 * @return mysqli
 */
function get_db_connection()
{
    $mysql = new conexion();
    $conn = $mysql->get_conexion();
    if (!$conn || $conn->connect_errno) {
        send_json_error('Error de conexión con la base de datos', 500);
    }
    return $conn;
}

/**
 * Emite una respuesta JSON en UTF-8 y establece el código de estado HTTP.
 *
 * @param mixed $data
 * @param int $statusCode
 */
function send_json($data, $statusCode = 200)
{
    if (!headers_sent()) {
        http_response_code($statusCode);
        header('Content-Type: application/json; charset=utf-8');
        header('X-Content-Type-Options: nosniff');
    }
    $json = json_encode($data, JSON_UNESCAPED_UNICODE);
    if ($json === false) {
        if (!headers_sent()) {
            http_response_code(500);
        }
        echo json_encode(array('ok' => false, 'mensaje' => 'Error al codificar JSON'), JSON_UNESCAPED_UNICODE);
        return;
    }
    echo $json;
}

/**
 * Envía una respuesta JSON de error y detiene la ejecución.
 *
 * @param string $message
 * @param int $statusCode
 */
function send_json_error($message, $statusCode = 400)
{
    send_json(array('ok' => false, 'mensaje' => $message), $statusCode);
    exit;
}

/**
 * Lee y valida un parámetro obligatorio no vacío desde GET o POST.
 *
 * @param string $method 'GET' o 'POST'
 * @param string $key
 * @return string
 */
function require_param($method, $key)
{
    $source = strtoupper($method) === 'POST' ? $_POST : $_GET;
    if (!isset($source[$key])) {
        send_json_error("Falta el parámetro obligatorio: $key", 400);
    }
    $value = trim((string) $source[$key]);
    if ($value === '') {
        send_json_error("El parámetro '$key' no puede estar vacío", 400);
    }
    return $value;
}

/**
 * Lee y valida un parámetro entero desde GET o POST.
 *
 * @param string $method 'GET' o 'POST'
 * @param string $key
 * @return int
 */
function require_int_param($method, $key)
{
    $raw = require_param($method, $key);
    $val = filter_var($raw, FILTER_VALIDATE_INT);
    if ($val === false) {
        send_json_error("El parámetro '$key' debe ser un número entero válido", 400);
    }
    return (int) $val;
}

/**
 * Lee y valida un parámetro numérico decimal con hasta 2 decimales (acepta '.' o ',').
 *
 * @param string $method 'GET' o 'POST'
 * @param string $key
 * @return float
 */
function require_decimal_param($method, $key)
{
    $raw = str_replace(',', '.', require_param($method, $key));
    if (!preg_match('/^-?\d+(?:\.\d{1,2})?$/', $raw)) {
        send_json_error("El parámetro '$key' debe ser un monto decimal válido de hasta 2 decimales", 400);
    }
    return round((float) $raw, 2);
}

/**
 * Formatea un valor monetario decimal con exactamente 2 decimales usando punto como separador.
 *
 * @param mixed $value
 * @return string
 */
function format_money_decimal($value)
{
    return number_format(round((float) $value, 2), 2, '.', '');
}

/**
 * Lee y valida un parámetro de fecha YYYY-MM-DD desde GET o POST.
 *
 * @param string $method 'GET' o 'POST'
 * @param string $key
 * @return string
 */
function require_date_param($method, $key)
{
    $raw = require_param($method, $key);
    if (!preg_match('/^(\d{4})-(\d{1,2})-(\d{1,2})$/', $raw, $m)) {
        send_json_error("El parámetro '$key' debe tener formato YYYY-MM-DD", 400);
    }
    if (!checkdate((int) $m[2], (int) $m[3], (int) $m[1])) {
        send_json_error("La fecha en '$key' no es válida", 400);
    }
    return sprintf('%04d-%02d-%02d', (int) $m[1], (int) $m[2], (int) $m[3]);
}

/**
 * Obtiene todas las filas como arreglos asociativos desde un mysqli_stmt ejecutado,
 * compatible tanto con mysqlnd (get_result) como con controladores mysqli heredados.
 *
 * @param mysqli_stmt $stmt
 * @return array
 */
function stmt_fetch_all_assoc($stmt)
{
    $rows = array();
    if (method_exists($stmt, 'get_result')) {
        $result = $stmt->get_result();
        if ($result instanceof mysqli_result) {
            while ($row = $result->fetch_assoc()) {
                $rows[] = $row;
            }
            $result->free();
        }
        return $rows;
    }

    $meta = $stmt->result_metadata();
    if (!$meta) {
        return $rows;
    }
    $fields = array();
    $rowRefs = array();
    while ($field = $meta->fetch_field()) {
        $fields[$field->name] = null;
        $rowRefs[] = &$fields[$field->name];
    }
    $meta->free();

    call_user_func_array(array($stmt, 'bind_result'), $rowRefs);
    while ($stmt->fetch()) {
        $copy = array();
        foreach ($fields as $k => $v) {
            $copy[$k] = $v;
        }
        $rows[] = $copy;
    }
    return $rows;
}

/**
 * Prepara, enlaza parámetros (manteniendo las variables en alcance hasta finalizar execute)
 * y ejecuta una sentencia SQL. Finaliza con HTTP 500 JSON si ocurre un fallo.
 *
 * @param mysqli $conn
 * @param string $sql
 * @param string $types
 * @param array $params
 * @return mysqli_stmt
 */
function prepare_and_execute($conn, $sql, $types = '', $params = array())
{
    $stmt = $conn->prepare($sql);
    if (!$stmt) {
        error_log('MySQL prepare error (' . $conn->errno . '): ' . $conn->error . ' | SQL: ' . $sql);
        send_json_error('Error interno al preparar la operación SQL', 500);
    }
    if ($types !== '' && !empty($params)) {
        $refs = array($types);
        foreach ($params as $idx => $value) {
            $refs[] = &$params[$idx];
        }
        call_user_func_array(array($stmt, 'bind_param'), $refs);
    }
    if (!$stmt->execute()) {
        error_log('MySQL execute error (' . $stmt->errno . '): ' . $stmt->error);
        $stmt->close();
        send_json_error('Error interno al ejecutar la operación SQL', 500);
    }
    return $stmt;
}

/**
 * Ejecuta una consulta SELECT preparada y devuelve todas las filas como arreglo asociativo.
 *
 * @param mysqli $conn
 * @param string $sql
 * @param string $types
 * @param array $params
 * @return array
 */
function fetch_all_prepared($conn, $sql, $types = '', $params = array())
{
    $stmt = prepare_and_execute($conn, $sql, $types, $params);
    $rows = stmt_fetch_all_assoc($stmt);
    $stmt->close();
    return $rows;
}

/**
 * Ejecuta una sentencia preparada INSERT/UPDATE/DELETE y devuelve el número de filas afectadas.
 *
 * @param mysqli $conn
 * @param string $sql
 * @param string $types
 * @param array $params
 * @return int
 */
function execute_prepared($conn, $sql, $types = '', $params = array())
{
    $stmt = prepare_and_execute($conn, $sql, $types, $params);
    $affected = $stmt->affected_rows;
    $stmt->close();
    return $affected;
}

/**
 * Invoca un procedimiento almacenado con marcadores, drena los resultados adicionales
 * y devuelve la columna 'mensaje' de la primera fila si existe.
 *
 * @param mysqli $conn
 * @param string $procName Nombre alfanumérico del procedimiento
 * @param string $types
 * @param array $params
 * @return string|null
 */
function call_procedure_message($conn, $procName, $types = '', $params = array())
{
    $placeholders = empty($params) ? '' : implode(', ', array_fill(0, count($params), '?'));
    $sql = "CALL `$procName`($placeholders)";
    $stmt = prepare_and_execute($conn, $sql, $types, $params);

    $rows = stmt_fetch_all_assoc($stmt);
    $stmt->close();

    // Drena los conjuntos de resultados adicionales generados por CALL para reutilizar la conexión.
    while ($conn->more_results() && $conn->next_result()) {
        $extra = $conn->store_result();
        if ($extra instanceof mysqli_result) {
            $extra->free();
        }
    }

    if (!empty($rows) && isset($rows[0]['mensaje'])) {
        return (string) $rows[0]['mensaje'];
    }
    return null;
}

/**
 * Resuelve parámetros de paginación seguros desde GET ('page' y 'limit').
 *
 * @param int $defaultLimit
 * @param int $maxLimit
 * @return array{page:int,limit:int}
 */
function resolve_pagination_params($defaultLimit = 20, $maxLimit = 100)
{
    $rawPage = isset($_GET['page']) ? (int) $_GET['page'] : 1;
    $rawLimit = isset($_GET['limit']) ? (int) $_GET['limit'] : (int) $defaultLimit;

    $page = $rawPage >= 1 ? $rawPage : 1;
    $limit = $rawLimit >= 1 ? min($rawLimit, (int) $maxLimit) : (int) $defaultLimit;

    return array(
        'page' => $page,
        'limit' => $limit,
    );
}

/**
 * Calcula los metadatos de paginación y ajusta la página si excede el máximo disponible.
 *
 * @param int $total
 * @param int $page
 * @param int $limit
 * @return array
 */
function build_pagination_meta($total, $page, $limit)
{
    $totalInt = max(0, (int) $total);
    $limitInt = max(1, (int) $limit);
    $totalPages = max(1, (int) ceil($totalInt / $limitInt));
    $safePage = min(max(1, (int) $page), $totalPages);
    $offset = ($safePage - 1) * $limitInt;
    $from = $totalInt === 0 ? 0 : ($offset + 1);
    $to = $totalInt === 0 ? 0 : min($totalInt, $offset + $limitInt);

    return array(
        'total' => $totalInt,
        'page' => $safePage,
        'limit' => $limitInt,
        'total_pages' => $totalPages,
        'offset' => $offset,
        'has_more' => $safePage < $totalPages,
        'from' => $from,
        'to' => $to,
    );
}

/**
 * Ejecuta una consulta paginada (COUNT(*) + SELECT ... LIMIT ? OFFSET ?).
 *
 * @param mysqli $conn
 * @param string $countSql Consulta que debe devolver una columna `total`.
 * @param string $dataSql Consulta sin LIMIT ni OFFSET (se agregan automáticamente).
 * @param string $types
 * @param array $params
 * @param int $page
 * @param int $limit
 * @return array{items:array,pagination:array}
 */
function fetch_paginated_prepared($conn, $countSql, $dataSql, $types, $params, $page, $limit)
{
    $countRows = fetch_all_prepared($conn, $countSql, $types, $params);
    $total = !empty($countRows) && isset($countRows[0]['total']) ? (int) $countRows[0]['total'] : 0;

    $meta = build_pagination_meta($total, $page, $limit);
    $dataParams = $params;
    $dataParams[] = (int) $meta['limit'];
    $dataParams[] = (int) $meta['offset'];

    $items = fetch_all_prepared(
        $conn,
        $dataSql . ' LIMIT ? OFFSET ?',
        $types . 'ii',
        $dataParams
    );

    return array(
        'items' => $items,
        'pagination' => $meta,
    );
}

/**
 * Devuelve la cantidad de caracteres Unicode de una cadena UTF-8 (no bytes).
 *
 * @param string $text
 * @return int
 */
function utf8_len($text)
{
    $str = (string) $text;
    if (function_exists('mb_strlen')) {
        return (int) mb_strlen($str, 'UTF-8');
    }
    $count = @preg_match_all('/./us', $str, $matches);
    return $count === false ? strlen($str) : (int) $count;
}

/**
 * Convierte una cadena UTF-8 a minúsculas respetando tildes y ñ.
 *
 * @param string $text
 * @return string
 */
function utf8_lower($text)
{
    $str = (string) $text;
    if (function_exists('mb_strtolower')) {
        return mb_strtolower($str, 'UTF-8');
    }
    return strtolower($str);
}

/**
 * Capitaliza el primer carácter Unicode de una cadena UTF-8 sin romper caracteres multibyte.
 *
 * @param string $text
 * @return string
 */
function utf8_ucfirst($text)
{
    $str = (string) $text;
    if ($str === '') {
        return '';
    }
    if (function_exists('mb_substr') && function_exists('mb_strtoupper')) {
        return mb_strtoupper(mb_substr($str, 0, 1, 'UTF-8'), 'UTF-8') . mb_substr($str, 1, null, 'UTF-8');
    }
    return ucfirst($str);
}

/**
 * Devuelve la clave HMAC usada para firmar QR dinámicos temporales.
 * En producción debe definirse mediante la variable de entorno APP_QR_SECRET.
 *
 * @return string
 */
function qr_hmac_secret()
{
    $env = getenv('APP_QR_SECRET');
    if ($env !== false && trim((string) $env) !== '') {
        return trim((string) $env);
    }
    return 'comedor-unap-hmac-qr-secret-2026';
}

/**
 * Calcula la ventana temporal discreta para rotación automática de QR dinámicos.
 *
 * @param int|null $timestamp
 * @param int $slotSeconds
 * @return int
 */
function qr_time_slot($timestamp = null, $slotSeconds = 60)
{
    $ts = $timestamp !== null ? (int) $timestamp : time();
    $step = max(10, (int) $slotSeconds);
    return (int) floor($ts / $step);
}

/**
 * Genera la firma HMAC-SHA256 truncada (12 hex) que vincula ticket, turno, token y ventana temporal.
 *
 * @param int $compId
 * @param string $turno
 * @param string $token
 * @param int $slot
 * @return string
 */
function qr_compute_signature($compId, $turno, $token, $slot)
{
    $canonical = ((int) $compId) . '|' . strtolower(trim((string) $turno)) . '|' . trim((string) $token) . '|' . ((int) $slot);
    return substr(hash_hmac('sha256', $canonical, qr_hmac_secret()), 0, 12);
}

/**
 * Construye el payload QR dinámico firmado válido durante la ventana temporal actual.
 *
 * @param int $compId
 * @param string $turno
 * @param string $token
 * @param int|null $timestamp
 * @param int $slotSeconds
 * @return string
 */
function qr_build_dynamic_payload($compId, $turno, $token, $timestamp = null, $slotSeconds = 60)
{
    $slot = qr_time_slot($timestamp, $slotSeconds);
    $sig = qr_compute_signature($compId, $turno, $token, $slot);
    return 'TICKET:' . ((int) $compId)
        . '|TIPO:' . strtoupper(trim((string) $turno))
        . '|TOKEN:' . trim((string) $token)
        . '|TS:' . $slot
        . '|SIG:' . $sig;
}

/**
 * Verifica la autenticidad criptográfica y vigencia temporal de un payload QR dinámico.
 *
 * @param int $compId
 * @param string $turno
 * @param string $token
 * @param int $slot
 * @param string $signature
 * @param int $toleranceSlots Margen de tolerancia en ventanas hacia atrás/adelante
 * @param int|null $nowTimestamp
 * @param int $slotSeconds
 * @return string 'ok' | 'expirado' | 'invalido'
 */
function qr_verify_dynamic_signature($compId, $turno, $token, $slot, $signature, $toleranceSlots = 1, $nowTimestamp = null, $slotSeconds = 60)
{
    $sigNorm = strtolower(trim((string) $signature));
    $slotInt = (int) $slot;
    if ($slotInt <= 0 || !preg_match('/^[0-9a-f]{12}$/', $sigNorm)) {
        return 'invalido';
    }

    $esperada = qr_compute_signature($compId, $turno, $token, $slotInt);
    if (!hash_equals($esperada, $sigNorm)) {
        return 'invalido';
    }

    $currentSlot = qr_time_slot($nowTimestamp, $slotSeconds);
    if (abs($currentSlot - $slotInt) > max(0, (int) $toleranceSlots)) {
        return 'expirado';
    }

    return 'ok';
}

/**
 * Valida la política mínima de contraseña para usuarios de la app móvil.
 *
 * @param string $password
 * @param int $minLen
 * @param int $maxLen
 * @return string|null Mensaje de error si incumple o null si es válida
 */
function validate_password_policy($password, $minLen = 6, $maxLen = 64)
{
    $len = utf8_len((string) $password);
    if ($len < $minLen) {
        return 'La clave debe tener al menos ' . (int) $minLen . ' caracteres.';
    }
    if ($len > $maxLen) {
        return 'La clave no puede superar los ' . (int) $maxLen . ' caracteres.';
    }
    return null;
}

/**
 * Emite un código temporal de recuperación (OTP de 6 dígitos, un solo uso) para una cuenta
 * móvil activa e invalida códigos pendientes anteriores.
 *
 * @param mysqli $conn
 * @param int $targetUsuId
 * @param int|null $adminUsuId
 * @param int $ttlMinutes
 * @return array{ok:bool,mensaje?:string,otp?:string,codigo?:string,nombre?:string,rol?:string,expira_minutos?:int}
 */
function generar_codigo_recuperacion_usuario($conn, $targetUsuId, $adminUsuId = null, $ttlMinutes = 15)
{
    $targetId = (int) $targetUsuId;
    $ttl = max(5, min(60, (int) $ttlMinutes));

    if (!$conn->begin_transaction()) {
        return array('ok' => false, 'mensaje' => 'No se pudo iniciar la generación del código temporal.');
    }

    try {
        $rows = fetch_all_prepared(
            $conn,
            "SELECT usu_id, usu_nombre, usu_apellido, usu_codigo_dni, usu_rol, usu_estado
             FROM usuario
             WHERE usu_id = ?
             LIMIT 1
             FOR UPDATE",
            'i',
            array($targetId)
        );

        if (empty($rows)) {
            $conn->rollback();
            return array('ok' => false, 'mensaje' => 'La cuenta seleccionada no existe.');
        }

        $usu = $rows[0];
        if (!in_array($usu['usu_rol'], array('alumno', 'secretaria', 'validador'), true)) {
            $conn->rollback();
            return array('ok' => false, 'mensaje' => 'Solo se generan códigos para cuentas de la app móvil.');
        }
        if ($usu['usu_estado'] !== 'activo') {
            $conn->rollback();
            return array('ok' => false, 'mensaje' => 'Activa la cuenta antes de generar un código temporal.');
        }

        execute_prepared(
            $conn,
            'UPDATE recuperacion_claves SET rec_usado_en = NOW() WHERE usu_id = ? AND rec_usado_en IS NULL',
            'i',
            array($targetId)
        );

        $otp = str_pad((string) random_int(0, 999999), 6, '0', STR_PAD_LEFT);
        $otpHash = hash('sha256', $otp);
        $adminIdParam = ($adminUsuId !== null && (int) $adminUsuId > 0) ? (int) $adminUsuId : null;

        execute_prepared(
            $conn,
            'INSERT INTO recuperacion_claves (usu_id, generado_por_admin_id, rec_codigo_hash, rec_expira_en)
             VALUES (?, ?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE))',
            'iisi',
            array($targetId, $adminIdParam, $otpHash, $ttl)
        );

        $conn->commit();
        return array(
            'ok' => true,
            'otp' => $otp,
            'codigo' => (string) $usu['usu_codigo_dni'],
            'nombre' => trim($usu['usu_nombre'] . ' ' . $usu['usu_apellido']),
            'rol' => (string) $usu['usu_rol'],
            'expira_minutos' => $ttl,
        );
    } catch (Throwable $e) {
        @$conn->rollback();
        return array('ok' => false, 'mensaje' => 'No se pudo generar el código temporal en este momento.');
    }
}
