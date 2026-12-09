<?php
declare(strict_types=1);

function patientQrDirectory(): string
{
    $configured = getenv('PATIENTS_QR_DIR');
    return $configured !== false && $configured !== ''
        ? rtrim($configured, DIRECTORY_SEPARATOR)
        : dirname(__DIR__) . DIRECTORY_SEPARATOR . 'SDN';
}

function patientQrAbsolutePath(string $relativePath): string
{
    if (!preg_match('~^SDN/patient_[1-9][0-9]*\.png$~', $relativePath)) {
        throw new RuntimeException('Chemin de QR code invalide');
    }

    return patientQrDirectory() . DIRECTORY_SEPARATOR . basename($relativePath);
}

function patientQrRelativePath(int $patientId): string
{
    return 'SDN/patient_' . $patientId . '.png';
}

function patientQrUrl(int $patientId): string
{
    $base = trim((string) getenv('PATIENTS_QR_BASE_URL'));
    $parts = $base === '' ? false : parse_url($base);

    if ($parts === false || !isset($parts['scheme'], $parts['host'])
        || !in_array(strtolower($parts['scheme']), ['http', 'https'], true)
        || isset($parts['query']) || isset($parts['fragment'])) {
        throw new RuntimeException('PATIENTS_QR_BASE_URL doit être une URL HTTP(S) configurée');
    }

    return rtrim($base, '/') . '/' . $patientId;
}

function generatePatientQr(int $patientId): string
{
    $autoload = dirname(__DIR__) . '/vendor/autoload.php';
    if (!is_file($autoload)) {
        throw new RuntimeException('Dépendances QR absentes. Exécutez composer install dans Framework/patients.');
    }
    require_once $autoload;

    $url = patientQrUrl($patientId);
    $relativePath = patientQrRelativePath($patientId);
    $absolutePath = patientQrAbsolutePath($relativePath);
    $directory = dirname($absolutePath);

    if (!is_dir($directory) && !mkdir($directory, 0750, true) && !is_dir($directory)) {
        throw new RuntimeException('Impossible de créer le dossier SDN');
    }
    if (file_exists($absolutePath)) {
        throw new RuntimeException('Un fichier QR existe déjà pour ce patient');
    }

    $qrCode = Endroid\QrCode\QrCode::create($url)
        ->setEncoding(new Endroid\QrCode\Encoding\Encoding('UTF-8'))
        ->setErrorCorrectionLevel(Endroid\QrCode\ErrorCorrectionLevel::High)
        ->setSize(360)
        ->setMargin(12)
        ->setRoundBlockSizeMode(Endroid\QrCode\RoundBlockSizeMode::Margin);

    try {
        (new Endroid\QrCode\Writer\PngWriter())->write($qrCode)->saveToFile($absolutePath);
    } catch (Throwable $e) {
        if (is_file($absolutePath)) {
            unlink($absolutePath);
        }
        throw $e;
    }

    return $relativePath;
}
