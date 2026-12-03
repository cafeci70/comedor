<?php
/**
 * Panel Web Administrador: gestión de cuentas de Validadores de Comedor (puerta/cola).
 */

require_once __DIR__ . '/personal_crud_helper.php';

admin_ejecutar_crud_personal(
    'validador',
    'validadores',
    'Panel Administrador - Validadores',
    'validadores.php',
    array(
        'singular' => 'Validador de Comedor',
        'plural' => 'Validadores de Puerta',
        'subtitulo' => 'Personal encargado de escanear y validar los tickets QR de alumnos en el comedor dentro del horario de atención.',
        'placeholder_dni' => 'Ej. 11223344',
    )
);
