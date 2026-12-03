<?php
/**
 * Panel Web Administrador: gestión de cuentas de Secretaría.
 */

require_once __DIR__ . '/personal_crud_helper.php';

admin_ejecutar_crud_personal(
    'secretaria',
    'secretarias',
    'Panel Administrador - Secretaría',
    'secretarias.php',
    array(
        'singular' => 'Secretaría',
        'plural' => 'Personal de Secretaría',
        'subtitulo' => 'Personal administrativo de oficina/caja encargado de recargas y menús desde la app móvil.',
        'placeholder_dni' => 'Ej. 23456789',
    )
);
