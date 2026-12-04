# Comedor — Tickets Comedor

Sistema para la venta de tickets de **desayuno**, **almuerzo** y **cena** de un comedor universitario.

- **`comedor-api/`** — Backend en PHP + MySQL con API JSON para la app móvil y panel web exclusivo de **Administrador** (reportes Highcharts v13.1.1, configuración de turnos y gestión de alumnos, secretaría y validadores).
- **`comedor-app/`** — App Android nativa en Java con arquitectura MVVM (responsiva para celular y tablet), acceso exclusivo para **Alumno**, **Secretaría** y **Validador**.

> **Proyecto base (plantilla):** Incluye datos ficticios de prueba. Para producción debes configurar tu propio dominio HTTPS, credenciales de base de datos y firma del APK.

## Estructura

```text
comedor/
├── comedor-api/
│   ├── alumno/          # compras, comprobaciones y tickets del alumno
│   ├── secretaria/      # acciones, registros y reportes JSON
│   ├── validador/       # validación QR y control de entregas en comedor
│   ├── admin/           # panel web administrador (reportes Highcharts, turnos y CRUD usuarios)
│   ├── conexion.php     # conexión MySQL y zona horaria
│   └── db_helper.php    # sesiones, validación y SQL preparado
├── comedor-app/         # proyecto Android (Gradle)
└── comedor.sql          # esquema + procedimientos + datos de prueba
```

## Requisitos

- **PHP 8.2+** con extensión `mysqli` y servidor web (Apache/Nginx).
- **MySQL 8.4 LTS** (o MariaDB 11.4 LTS).
- **JDK 17** y **Android SDK** (Gradle 8.9 incluido en el wrapper).

## Puesta en marcha

### 1. Base de datos

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS comedor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p --default-character-set=utf8mb4 comedor < comedor.sql
```

### 2. API PHP

Publicar `comedor-api/` en el servidor web para que responda en `https://<host>/comedor-api/`.
Configurar mediante variables de entorno:

| Variable | Default | Descripción |
|---|---|---|
| `DB_HOST` | `localhost` | Host de MySQL |
| `DB_USER` | `root` | Usuario de MySQL |
| `DB_PASS` | *(vacío)* | Contraseña de MySQL |
| `DB_NAME` | `comedor` | Nombre de la base de datos |
| `APP_TIMEZONE` | `America/Lima` | Zona horaria (sincroniza PHP y MySQL) |
| `APP_QR_SECRET` | *(clave plantilla local)* | Secreto HMAC-SHA256 para firmar QR dinámicos temporales |

Configura estas variables en el entorno de tu servidor web, PHP-FPM, sistema operativo o contenedor según tu plataforma:
- **`DB_PASS`:** déjala vacía solo si tu instancia local de MySQL no utiliza contraseña; en entornos con clave asignada (locales o producción), define aquí la contraseña correspondiente.
- **`APP_QR_SECRET`:** en producción debes reemplazarla por una clave secreta propia, larga y aleatoria (no mantengas la clave por defecto de plantilla).
- **`APP_TIMEZONE`:** ajústala si operas en otro huso horario para mantener sincronizados PHP y MySQL.

Panel web del Administrador (reportes, configuración de turnos y gestión de usuarios): `https://<host>/comedor-api/admin/` (`index.php`).

### 3. App Android

Configurar la URL del servidor en `comedor-app/gradle.properties`:

- **`API_BASE_URL_DEBUG`** (desarrollo, permite HTTP): `http://10.0.2.2` para emulador o `http://<IP-LAN>` para dispositivo físico.
- **`API_BASE_URL`** (producción, exige HTTPS): `https://tu-dominio.com`.

Compilar APK de prueba:

```bash
cd comedor-app
./gradlew assembleDebug
```

### 4. Compilar Release firmado (opcional)

Crear un keystore (fuera del repositorio) y definir las variables antes de compilar:

```powershell
keytool -genkeypair -v -keystore comedor.jks -alias comedor -keyalg RSA -keysize 2048 -validity 10000

$env:COMEDOR_KEYSTORE = "C:\ruta\comedor.jks"
$env:COMEDOR_STORE_PASSWORD = "tu-contraseña"
$env:COMEDOR_KEY_PASSWORD = "tu-contraseña"
$env:COMEDOR_KEY_ALIAS = "comedor"
.\gradlew.bat assembleRelease
```

*(Sin estas variables, `assembleRelease` genera `app-release-unsigned.apk`).*

## Usuarios de prueba

| Rol | Acceso permitido | Código / DNI | Clave |
|---|---|---|---|
| Alumno (no becado) | Solo App Android | `0000000001` | `0000000001` |
| Alumno (becado) | Solo App Android | `0000000002` | `0000000002` |
| Secretaría | Solo App Android | `12345678` | `12345678` |
| Validador | Solo App Android | `11223344` | `11223344` |
| Administrador | Solo Panel Web | `87654321` | `87654321` |

## Funcionamiento y seguridad

| Rol | Canal | Responsabilidades principales |
|---|---|---|
| **Alumno** | App Android | Consultar menús, horarios y tarifas, comprar tickets, mostrar su QR dinámico (`VIGENTE`, `USADO`, `VENCIDO`) y cambiar/recuperar su clave. |
| **Secretaría** | App Android | Recargar y ajustar saldo decimal (`DECIMAL(10,2)`), gestionar stock de becados, registrar menús, ver historial de caja y cambiar/recuperar su clave. |
| **Validador** | App Android | Validar QR dinámico anti-captura (con respaldo manual por código) dentro del horario vigente, revisar entregas del día y cambiar/recuperar su clave. |
| **Administrador** | Panel Web | Configurar turnos, horarios y tarifas decimales, gestionar usuarios, emitir códigos OTP temporales, auditar movimientos y ver reportes (`claro`/`oscuro`). |

- **Turnos, tarifas y QR dinámico:** El Administrador configura disponibilidad, horarios (`hora_inicio`–`hora_fin`) y precios en soles (`DECIMAL(10,2)`) desde `/comedor-api/admin/turnos.php`. Los tickets vigentes emiten un QR dinámico firmado con HMAC-SHA256 que rota automáticamente (`QR_EXPIRADO_CAPTURA` ante capturas desactualizadas); el Validador cambia `pendiente` → `usado` y los tickets no canjeados tras `hora_fin` pasan a `vencido` sin reembolso.
- **Auditoría y paginación:** Cada recarga, ajuste manual y compra con saldo queda registrada en `movimientos_saldo` (`/comedor-api/admin/movimientos.php` y ficha del alumno en Secretaría). Los listados web y reportes móviles usan paginación SQL.
- **Claves, sesiones y endurecimiento HTTP:** Cuentas unificadas en `usuario` con claves `bcrypt` (`password_hash()` / `password_verify()`), cambio de contraseña propio desde la app, recuperación mediante OTP temporal de un solo uso (6 dígitos, 15 min) emitido en el panel web, sesiones aisladas (`COMEDORAPI` / `COMEDORADMIN`), protección CSRF, cabeceras defensivas (`X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy`, `CSP`), validación estricta de método (`GET`/`POST`), codificación UTF-8 sin BOM (`utf8mb4_unicode_ci`) y HTTPS obligatorio en builds `release`.
- **Video de bienvenida (opcional):** Coloca un archivo en `comedor-app/app/src/main/res/raw/introduccion.mp4` para reproducirlo en el inicio del alumno (si no existe, se oculta automáticamente).
