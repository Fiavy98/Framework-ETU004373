<?php
declare(strict_types=1);

require_once dirname(__DIR__) . '/shared/database.php';
require_once dirname(__DIR__) . '/shared/qr_storage.php';

header('Cache-Control: no-store');
header('X-Content-Type-Options: nosniff');

function qrRespond(int $status, $body): never
{
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($body, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
    exit;
}

function qrEscape($value, string $fallback = 'Non renseigné'): string
{
    $text = $value === null || trim((string) $value) === '' ? $fallback : (string) $value;
    return htmlspecialchars($text, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function qrRenderPatient(array $patient): never
{
    $name = qrEscape($patient['prenom']) . ' ' . qrEscape($patient['nom']);
    $blood = qrEscape($patient['groupe_sanguin']);
    $allergies = qrEscape($patient['allergies'], 'Aucune allergie renseignée');
    $history = qrEscape($patient['antecedents_medicaux'], 'Aucun antécédent renseigné');

    header('Content-Type: text/html; charset=utf-8');
    http_response_code(200);
    ?>
    <!doctype html>
    <html lang="fr">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="robots" content="noindex, nofollow, noarchive">
        <title>Fiche patient — <?= $name ?></title>
        <style>
            :root{color-scheme:light;--ink:#17324d;--muted:#68798b;--line:#e3ebf0;--blue:#176d83;--mint:#e7f5f1;--paper:#fff;--canvas:#f2f6f8;--gold:#f2bd68}
            *{box-sizing:border-box}body{margin:0;background:var(--canvas);color:var(--ink);font:16px/1.55 Inter,ui-sans-serif,system-ui,-apple-system,"Segoe UI",sans-serif}
            .hero{background:linear-gradient(120deg,#12364f,#176d83);padding:38px 20px 76px;color:#fff}.hero-inner,.layout{width:min(920px,100% - 32px);margin:0 auto}.brand{display:flex;align-items:center;gap:12px;color:#d9edf0;font-size:.83rem;font-weight:700;letter-spacing:.12em;text-transform:uppercase}.brand-mark{display:grid;place-items:center;width:38px;height:38px;border:1px solid #ffffff54;border-radius:12px;font-size:1.15rem}.hero h1{margin:28px 0 4px;font-size:clamp(2rem,6vw,3.1rem);line-height:1.08;letter-spacing:-.04em}.hero p{margin:0;color:#d7e9ec}.layout{position:relative;margin-top:-42px;padding-bottom:42px}.notice{margin:0 0 18px;padding:12px 16px;border:1px solid #f2d8a9;border-radius:12px;background:#fff8ea;color:#72521d;font-size:.9rem}
            .card{margin:16px 0;padding:clamp(20px,4vw,30px);border:1px solid var(--line);border-radius:18px;background:var(--paper);box-shadow:0 12px 34px #18364a0b}.card-head{display:flex;align-items:center;gap:12px;margin-bottom:20px}.icon{display:grid;place-items:center;width:42px;height:42px;flex:0 0 42px;border-radius:13px;background:var(--mint);color:var(--blue);font-size:1.15rem}.card h2{margin:0;font-size:1.2rem;letter-spacing:-.02em}.sub{margin:3px 0 0;color:var(--muted);font-size:.9rem}.grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:0 22px}.field{padding:13px 0;border-top:1px solid var(--line);min-width:0}.field dt{margin-bottom:4px;color:var(--muted);font-size:.78rem;font-weight:700;letter-spacing:.07em;text-transform:uppercase}.field dd{margin:0;overflow-wrap:anywhere;font-weight:560}.medical{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}.medical-item{min-height:118px;padding:17px;border:1px solid var(--line);border-radius:14px;background:#fbfdfd}.medical-item dt{margin-bottom:10px;color:var(--muted);font-size:.78rem;font-weight:700;letter-spacing:.07em;text-transform:uppercase}.medical-item dd{margin:0;overflow-wrap:anywhere;font-weight:600}.blood{display:inline-flex;align-items:center;justify-content:center;min-width:48px;padding:5px 11px;border-radius:999px;background:#fff0eb;color:#ad4939;font-size:1.05rem;font-weight:800}.foot{padding:12px;text-align:center;color:var(--muted);font-size:.82rem}
            @media(max-width:620px){.hero{padding-top:26px}.grid,.medical{grid-template-columns:1fr}.field{padding:11px 0}.medical-item{min-height:0}.card{border-radius:15px}}
        </style>
    </head>
    <body>
        <header class="hero">
            <div class="hero-inner">
                <div class="brand"><span class="brand-mark" aria-hidden="true">+</span> Espace santé</div>
                <h1><?= $name ?></h1>
                <p>Fiche patient <strong>#<?= (int) $patient['id'] ?></strong></p>
            </div>
        </header>
        <main class="layout">
            <p class="notice">Ces informations personnelles et médicales sont confidentielles. Fermez cette page après consultation.</p>

            <section class="card" aria-labelledby="personal-heading">
                <div class="card-head"><span class="icon" aria-hidden="true">◎</span><div><h2 id="personal-heading">Informations personnelles</h2><p class="sub">Coordonnées et identité du patient</p></div></div>
                <dl class="grid">
                    <div class="field"><dt>Nom</dt><dd><?= qrEscape($patient['nom']) ?></dd></div>
                    <div class="field"><dt>Prénom</dt><dd><?= qrEscape($patient['prenom']) ?></dd></div>
                    <div class="field"><dt>Date de naissance</dt><dd><?= qrEscape($patient['date_naissance']) ?></dd></div>
                    <div class="field"><dt>Sexe</dt><dd><?= qrEscape($patient['sexe']) ?></dd></div>
                    <div class="field"><dt>Téléphone</dt><dd><?= qrEscape($patient['telephone']) ?></dd></div>
                    <div class="field"><dt>Email</dt><dd><?= qrEscape($patient['email']) ?></dd></div>
                    <div class="field"><dt>Adresse</dt><dd><?= qrEscape($patient['adresse']) ?></dd></div>
                </dl>
            </section>

            <section class="card" aria-labelledby="medical-heading">
                <div class="card-head"><span class="icon" aria-hidden="true">✚</span><div><h2 id="medical-heading">Informations médicales</h2><p class="sub">Données du dossier médical</p></div></div>
                <dl class="medical">
                    <div class="medical-item"><dt>Groupe sanguin</dt><dd><span class="blood"><?= $blood ?></span></dd></div>
                    <div class="medical-item"><dt>Allergies</dt><dd><?= $allergies ?></dd></div>
                    <div class="medical-item"><dt>Antécédents</dt><dd><?= $history ?></dd></div>
                </dl>
            </section>
            <footer class="foot">Fiche consultée via le QR Code du patient.</footer>
        </main>
    </body>
    </html>
    <?php
    exit;
}

function qrPathParts(): array
{
    $path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/';
    $scriptDirectory = str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? ''));
    $scriptDirectory = rtrim($scriptDirectory, '/.');
    if ($scriptDirectory !== '' && str_starts_with($path, $scriptDirectory . '/')) {
        $path = substr($path, strlen($scriptDirectory));
    }

    return explode('/', trim($path, '/'));
}

function qrRequireService(): void
{
    $expected = getenv('PATIENTS_API_KEY') ?: 'patients-local';
    $provided = $_SERVER['HTTP_X_PATIENTS_API_KEY'] ?? '';
    if (!hash_equals($expected, $provided)) {
        qrRespond(401, ['error' => 'Service non autorisé']);
    }
}

function qrRequireDoctor(): array
{
    $role = $_SERVER['HTTP_X_USER_ROLE'] ?? '';
    $id = filter_var($_SERVER['HTTP_X_USER_ID'] ?? null, FILTER_VALIDATE_INT);
    if (!$id || $role !== 'MEDECIN') {
        qrRespond(403, ['error' => 'Accès médecin requis']);
    }

    $pdo = patientsDb();
    $statement = $pdo->prepare(
        'SELECT u.id FROM utilisateurs u JOIN medecins m ON m.utilisateur_id = u.id WHERE u.id = ? AND u.role = \'MEDECIN\''
    );
    $statement->execute([(int) $id]);
    if (!$statement->fetchColumn()) {
        qrRespond(403, ['error' => 'Compte médecin invalide']);
    }

    return ['id' => (int) $id, 'role' => $role];
}

$parts = qrPathParts();
$method = $_SERVER['REQUEST_METHOD'];
$pdo = patientsDb();

// Route interne appelée par le contrôleur Java pour afficher le PNG.
if (count($parts) === 4 && $parts[0] === 'qr' && $parts[1] === 'internal'
    && $parts[2] === 'image' && ctype_digit($parts[3]) && $method === 'GET') {
    qrRequireService();
    qrRequireDoctor();

    $statement = $pdo->prepare('SELECT chemin_fichier FROM qr_codes WHERE patient_id = ? AND actif = 1');
    $statement->execute([(int) $parts[3]]);
    $relativePath = $statement->fetchColumn();
    if (!$relativePath) {
        qrRespond(404, ['error' => 'QR code introuvable']);
    }

    try {
        $file = patientQrAbsolutePath((string) $relativePath);
    } catch (Throwable $e) {
        qrRespond(500, ['error' => 'Chemin QR invalide']);
    }
    if (!is_file($file)) {
        qrRespond(404, ['error' => 'Image QR introuvable']);
    }

    header('Content-Type: image/png');
    header('Content-Length: ' . filesize($file));
    readfile($file);
    exit;
}

// Route QR affichée en HTML dans le navigateur ; JSON reste disponible via Accept: application/json.
if (count($parts) === 3 && $parts[0] === 'qr' && $parts[1] === 'patient'
    && ctype_digit($parts[2]) && $method === 'GET') {
    $statement = $pdo->prepare(
        'SELECT p.id, p.nom, p.prenom, p.date_naissance, p.sexe, p.telephone, p.adresse, u.email
                , d.groupe_sanguin, d.allergies, d.antecedents_medicaux
         FROM patients p
         JOIN utilisateurs u ON u.id = p.utilisateur_id
         JOIN qr_codes q ON q.patient_id = p.id AND q.actif = 1
         LEFT JOIN dossiers_medicaux d ON d.patient_id = p.id
         WHERE p.id = ? AND u.role = \'PATIENT\''
    );
    $statement->execute([(int) $parts[2]]);
    $patient = $statement->fetch();

    if (!$patient) {
        qrRespond(404, ['error' => 'Patient introuvable']);
    }

    if (str_contains(strtolower($_SERVER['HTTP_ACCEPT'] ?? ''), 'application/json')) {
        qrRespond(200, ['patient' => $patient]);
    }

    qrRenderPatient($patient);
}

qrRespond(404, ['error' => 'Route API QR inconnue']);
