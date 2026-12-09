<?php
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/';

if (str_starts_with($path, '/qr/')) {
    require dirname(__DIR__) . '/qr-api/index.php';
    return;
}

$apiDirectory = __DIR__;
$file = $apiDirectory . $path;
if ($path !== '/' && is_file($file)) {
    return false;
}
require $apiDirectory . '/index.php';
