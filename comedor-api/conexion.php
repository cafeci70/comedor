<?php

/**
 * Envoltorio de conexión a la base de datos mediante variables de entorno,
 * con valores por defecto para desarrollo local.
 */
class conexion
{
    /** @var mysqli|null */
    private $conn;

    public function __construct()
    {
        $host = getenv('DB_HOST') !== false ? getenv('DB_HOST') : 'localhost';
        $user = getenv('DB_USER') !== false ? getenv('DB_USER') : 'root';
        $pass = getenv('DB_PASS') !== false ? getenv('DB_PASS') : 'root';
        $db   = getenv('DB_NAME') !== false ? getenv('DB_NAME') : 'comedor';

        mysqli_report(MYSQLI_REPORT_OFF);
        $this->conn = @new mysqli($host, $user, $pass, $db);

        if ($this->conn && !$this->conn->connect_errno) {
            if (!$this->conn->set_charset('utf8mb4')) {
                if (!$this->conn->query("SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci")) {
                    error_log('MySQL utf8mb4 charset error: ' . $this->conn->error);
                }
            }
            $tzName = getenv('APP_TIMEZONE');
            if ($tzName === false || trim($tzName) === '') {
                $tzName = 'America/Lima';
            }
            @date_default_timezone_set($tzName);
            try {
                $tz = new DateTimeZone(date_default_timezone_get());
                $offsetSeconds = $tz->getOffset(new DateTimeImmutable('now', new DateTimeZone('UTC')));
                $sign = $offsetSeconds >= 0 ? '+' : '-';
                $abs = abs($offsetSeconds);
                $mysqlOffset = sprintf('%s%02d:%02d', $sign, (int) floor($abs / 3600), (int) floor(($abs % 3600) / 60));
                if (!$this->conn->query("SET time_zone = '$mysqlOffset'")) {
                    error_log('MySQL timezone sync error: ' . $this->conn->error);
                }
            } catch (Exception $e) {
                error_log('Timezone sync error: ' . $e->getMessage());
            }
        } elseif ($this->conn) {
            error_log('MySQL connection error (' . $this->conn->connect_errno . '): ' . $this->conn->connect_error);
        } else {
            error_log('MySQL connection error: unable to instantiate mysqli');
        }
    }

    /**
     * @return mysqli|null
     */
    public function get_conexion()
    {
        return $this->conn;
    }
}
