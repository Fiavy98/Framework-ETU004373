<?php
declare(strict_types=1);

require_once __DIR__ . '/shared/database.php';
require_once __DIR__ . '/shared/qr_storage.php';

$pdo = patientsDb();
$patients = $pdo->query(
    'SELECT p.id FROM patients p LEFT JOIN qr_codes q ON q.patient_id = p.id WHERE q.id IS NULL ORDER BY p.id'
)->fetchAll(PDO::FETCH_COLUMN);

foreach ($patients as $value) {
    $patientId = (int) $value;
    $relativePath = patientQrRelativePath($patientId);
    $createdFile = null;

    try {
        $pdo->beginTransaction();
        $relativePath = generatePatientQr($patientId);
        $createdFile = patientQrAbsolutePath($relativePath);
        $statement = $pdo->prepare('INSERT INTO qr_codes(patient_id, chemin_fichier) VALUES(?, ?)');
        $statement->execute([$patientId, $relativePath]);
        $pdo->commit();
        echo "QR créé pour le patient {$patientId}\n";
    } catch (Throwable $e) {
        if ($pdo->inTransaction()) {
            $pdo->rollBack();
        }
        if ($createdFile !== null && is_file($createdFile)) {
            unlink($createdFile);
        }
        fwrite(STDERR, "Échec pour patient {$patientId} : {$e->getMessage()}\n");
        exit(1);
    }
}

echo count($patients) === 0 ? "Aucun QR manquant.\n" : "QR manquants générés : " . count($patients) . "\n";
