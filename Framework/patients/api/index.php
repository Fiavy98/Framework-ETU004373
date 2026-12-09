<?php
declare(strict_types=1);

require_once dirname(__DIR__) . '/shared/database.php';
require_once dirname(__DIR__) . '/shared/qr_storage.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function respond(int $status, $body): never {
    http_response_code($status);
    echo json_encode($body, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
    exit;
}
function input(): array {
    $raw = file_get_contents('php://input');
    $data = json_decode($raw ?: '', true);
    if (!is_array($data)) respond(400, ['error' => 'Corps JSON invalide']);
    return $data;
}
function db(): PDO {
    return patientsDb();
}
function requireService(): void {
    $expected = getenv('PATIENTS_API_KEY') ?: '';
    $provided = $_SERVER['HTTP_X_PATIENTS_API_KEY'] ?? '';
    if ($expected === '' || !hash_equals($expected, $provided)) respond(401, ['error' => 'Service non autorisé']);
}
function actor(): array {
    $role = $_SERVER['HTTP_X_USER_ROLE'] ?? '';
    $id = filter_var($_SERVER['HTTP_X_USER_ID'] ?? null, FILTER_VALIDATE_INT);
    if (!$id || !in_array($role, ['PATIENT', 'MEDECIN'], true)) respond(401, ['error' => 'Authentification requise']);
    $statement = db()->prepare('SELECT role FROM utilisateurs WHERE id = ?');
    $statement->execute([(int)$id]);
    if ($statement->fetchColumn() !== $role) respond(401, ['error' => 'Compte invalide']);
    return ['id' => (int)$id, 'role' => $role];
}
function requireDoctor(array $user): void {
    if ($user['role'] !== 'MEDECIN') respond(403, ['error' => 'Accès médecin requis']);
    $statement = db()->prepare('SELECT id FROM medecins WHERE utilisateur_id = ?');
    $statement->execute([$user['id']]);
    if (!$statement->fetchColumn()) respond(403, ['error' => 'Compte médecin invalide']);
}
function patientId(PDO $pdo, int $userId): int {
    $s = $pdo->prepare('SELECT id FROM patients WHERE utilisateur_id = ?'); $s->execute([$userId]);
    $id = $s->fetchColumn(); if (!$id) respond(404, ['error' => 'Patient introuvable']); return (int)$id;
}
function validDate($value): bool {
    if ($value === null || $value === '') return true;
    $date = DateTime::createFromFormat('!Y-m-d', (string)$value);
    return $date !== false && $date->format('Y-m-d') === $value;
}

requireService();
$pdo = null;
$method = $_SERVER['REQUEST_METHOD'];
$path = trim(parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?? '', '/');
$parts = explode('/', $path);
$resource = end($parts);
$generatedQrFile = null;

try {
    $pdo = db();
    if ($method === 'POST' && $resource === 'register') {
        $d = input();
        foreach (['nom','prenom','email','mot_de_passe'] as $field) if (empty($d[$field]) || !is_string($d[$field])) respond(422, ['error' => "Champ requis : $field"]);
        if (!filter_var($d['email'], FILTER_VALIDATE_EMAIL) || strlen($d['mot_de_passe']) < 10) respond(422, ['error' => 'Email invalide ou mot de passe trop court (10 caractères minimum)']);
        if (isset($d['sexe']) && $d['sexe'] !== '' && !in_array($d['sexe'], ['M','F','AUTRE'], true)) respond(422, ['error' => 'Sexe invalide']);
        if (!validDate($d['date_naissance'] ?? null)) respond(422, ['error' => 'Date de naissance invalide']);
        $pdo->beginTransaction();
        $s = $pdo->prepare("INSERT INTO utilisateurs(email,mot_de_passe,role) VALUES(?,?,'PATIENT')");
        $s->execute([strtolower(trim($d['email'])), password_hash($d['mot_de_passe'], PASSWORD_DEFAULT)]); $uid = (int)$pdo->lastInsertId();
        $s = $pdo->prepare('INSERT INTO patients(utilisateur_id,nom,prenom,date_naissance,sexe,telephone,adresse) VALUES(?,?,?,?,?,?,?)');
        $s->execute([$uid, trim($d['nom']), trim($d['prenom']), $d['date_naissance'] ?: null, $d['sexe'] ?: null, $d['telephone'] ?? null, $d['adresse'] ?? null]);
        $patientId = (int) $pdo->lastInsertId();
        $qrPath = generatePatientQr($patientId);
        $generatedQrFile = patientQrAbsolutePath($qrPath);
        $s = $pdo->prepare('INSERT INTO qr_codes(patient_id,chemin_fichier) VALUES(?,?)');
        $s->execute([$patientId, $qrPath]);
        $pdo->commit(); respond(201, ['id' => $uid, 'patient_id' => $patientId, 'email' => strtolower(trim($d['email'])), 'role' => 'PATIENT', 'nom' => trim($d['prenom'].' '.$d['nom'])]);
    }
    if ($method === 'POST' && $resource === 'login') {
        $d = input(); $s = $pdo->prepare('SELECT u.id,u.email,u.mot_de_passe,u.role, COALESCE(CONCAT(p.prenom," ",p.nom),CONCAT(m.prenom," ",m.nom)) AS nom FROM utilisateurs u LEFT JOIN patients p ON p.utilisateur_id=u.id LEFT JOIN medecins m ON m.utilisateur_id=u.id WHERE u.email=? AND ((u.role="PATIENT" AND p.id IS NOT NULL) OR (u.role="MEDECIN" AND m.id IS NOT NULL))');
        $s->execute([strtolower(trim((string)($d['email'] ?? '')))]); $row = $s->fetch();
        if (!$row || !password_verify((string)($d['mot_de_passe'] ?? ''), $row['mot_de_passe'])) respond(401, ['error' => 'Identifiants incorrects']);
        unset($row['mot_de_passe']); respond(200, $row);
    }
    $user = actor();
    if ($resource === 'me') {
        if ($user['role'] !== 'PATIENT') respond(403, ['error' => 'Accès patient requis']);
        $pid = patientId($pdo, $user['id']);
        $parts = ['patients', (string)$pid];
        $resource = (string)$pid;
    }
    if ($method === 'GET' && $resource === 'patients') {
        requireDoctor($user);
        $rows = $pdo->query('SELECT p.id,p.nom,p.prenom,p.date_naissance,p.sexe,p.telephone,p.adresse,u.email FROM patients p JOIN utilisateurs u ON u.id=p.utilisateur_id ORDER BY p.nom,p.prenom')->fetchAll(); respond(200, $rows);
    }
    if (isset($parts[count($parts)-2]) && $parts[count($parts)-2] === 'patients' && ctype_digit($resource)) {
        $pid = (int)$resource;
        $s = $pdo->prepare('SELECT p.id,p.utilisateur_id,p.nom,p.prenom,p.date_naissance,p.sexe,p.telephone,p.adresse,u.email FROM patients p JOIN utilisateurs u ON u.id=p.utilisateur_id WHERE p.id=?'); $s->execute([$pid]); $patient = $s->fetch();
        if (!$patient) respond(404, ['error' => 'Patient introuvable']);
        if ($method === 'GET') {
            if ($user['role'] === 'PATIENT' && (int)$patient['utilisateur_id'] !== $user['id']) respond(403, ['error' => 'Accès refusé']);
            unset($patient['utilisateur_id']); respond(200, $patient);
        }
        if ($method === 'PUT') {
            if ($user['role'] !== 'PATIENT' || (int)$patient['utilisateur_id'] !== $user['id']) respond(403, ['error' => 'Modification de votre propre profil uniquement']);
            $d = input(); foreach (['nom','prenom','email'] as $f) if (empty($d[$f])) respond(422, ['error' => "Champ requis : $f"]);
            if (!filter_var($d['email'], FILTER_VALIDATE_EMAIL)) respond(422, ['error' => 'Email invalide']);
            if (isset($d['sexe']) && $d['sexe'] !== '' && !in_array($d['sexe'], ['M','F','AUTRE'], true)) respond(422, ['error' => 'Sexe invalide']);
            if (!validDate($d['date_naissance'] ?? null)) respond(422, ['error' => 'Date de naissance invalide']);
            $u = $pdo->prepare('UPDATE utilisateurs SET email=? WHERE id=?'); $u->execute([strtolower(trim((string)$d['email'])), $user['id']]);
            $s = $pdo->prepare('UPDATE patients SET nom=?,prenom=?,date_naissance=?,sexe=?,telephone=?,adresse=? WHERE id=?'); $s->execute([trim($d['nom']),trim($d['prenom']),$d['date_naissance'] ?: null,$d['sexe'] ?: null,$d['telephone'] ?? null,$d['adresse'] ?? null,$pid]);
            if (!empty($d['mot_de_passe'])) { if (strlen($d['mot_de_passe']) < 10) respond(422, ['error' => 'Mot de passe trop court']); $s=$pdo->prepare('UPDATE utilisateurs SET mot_de_passe=? WHERE id=?'); $s->execute([password_hash($d['mot_de_passe'], PASSWORD_DEFAULT),$user['id']]); }
            respond(200, ['ok' => true]);
        }
        if ($method === 'DELETE') {
            if ($user['role'] !== 'PATIENT' || (int)$patient['utilisateur_id'] !== $user['id']) respond(403, ['error' => 'Suppression de votre propre compte uniquement']);
            $qr = $pdo->prepare('SELECT chemin_fichier FROM qr_codes WHERE patient_id=?');
            $qr->execute([$pid]);
            $qrPath = $qr->fetchColumn();
            $s = $pdo->prepare('DELETE FROM utilisateurs WHERE id=?'); $s->execute([$user['id']]);
            if ($qrPath) { $file = patientQrAbsolutePath((string) $qrPath); if (is_file($file)) unlink($file); }
            respond(200, ['ok' => true]);
        }
    }
    if ($resource === 'dossier' && isset($parts[count($parts)-2]) && ctype_digit($parts[count($parts)-2])) {
        requireDoctor($user); $pid=(int)$parts[count($parts)-2];
        if ($method === 'GET') { $s=$pdo->prepare('SELECT d.id,d.patient_id,d.groupe_sanguin,d.allergies,d.antecedents_medicaux,d.date_creation,m.nom AS medecin_nom,m.prenom AS medecin_prenom FROM dossiers_medicaux d LEFT JOIN medecins m ON m.utilisateur_id=d.medecin_utilisateur_id WHERE d.patient_id=?'); $s->execute([$pid]); respond(200, $s->fetch() ?: (object)[]); }
        if ($method === 'POST') { $d=input(); $blood=['A+','A-','B+','B-','AB+','AB-','O+','O-','Inconnu']; if (!in_array($d['groupe_sanguin'] ?? '',$blood,true)) respond(422,['error'=>'Groupe sanguin invalide']); $check=$pdo->prepare('SELECT id FROM patients WHERE id=?');$check->execute([$pid]);if(!$check->fetchColumn())respond(404,['error'=>'Patient introuvable']); $s=$pdo->prepare('INSERT INTO dossiers_medicaux(patient_id,medecin_utilisateur_id,groupe_sanguin,allergies,antecedents_medicaux) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE medecin_utilisateur_id=VALUES(medecin_utilisateur_id),groupe_sanguin=VALUES(groupe_sanguin),allergies=VALUES(allergies),antecedents_medicaux=VALUES(antecedents_medicaux)'); $s->execute([$pid,$user['id'],$d['groupe_sanguin'],$d['allergies']??'',$d['antecedents_medicaux']??'']);respond(201,['ok'=>true]); }
    }
    respond(404, ['error' => 'Route API inconnue']);
} catch (PDOException $e) {
    if ($pdo instanceof PDO && $pdo->inTransaction()) $pdo->rollBack();
    if ($generatedQrFile !== null && is_file($generatedQrFile)) unlink($generatedQrFile);
    if ($e->getCode() === '23000') respond(409, ['error' => 'Cette adresse email est déjà utilisée']);
    error_log($e->getMessage()); respond(500, ['error' => 'Erreur base de données']);
} catch (Throwable $e) { if ($pdo instanceof PDO && $pdo->inTransaction()) $pdo->rollBack(); if ($generatedQrFile !== null && is_file($generatedQrFile)) unlink($generatedQrFile); error_log($e->getMessage()); respond(500, ['error' => $e instanceof RuntimeException ? $e->getMessage() : 'Erreur interne']); }
