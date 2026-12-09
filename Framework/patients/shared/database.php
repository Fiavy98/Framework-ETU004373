<?php
declare(strict_types=1);

function patientsDb(): PDO
{
    static $pdo = null;

    if ($pdo === null) {
        $dsn = getenv('PATIENTS_DB_DSN') ?: 'mysql:host=127.0.0.1;dbname=gestion_patient;charset=utf8mb4';
        $user = getenv('PATIENTS_DB_USER') ?: 'root';
        $password = getenv('PATIENTS_DB_PASSWORD') ?: '';

        $pdo = new PDO($dsn, $user, $password, [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        ]);
    }

    return $pdo;
}
