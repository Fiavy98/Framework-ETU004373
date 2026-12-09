<%@ page contentType="text/html; charset=UTF-8" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Gestion des patients</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="card">
        <p class="eyebrow">ESPACE DE SANTÉ</p>
        <h1>Gestion des patients</h1>
        <p>Un espace sécurisé pour gérer les profils patients et consulter les dossiers médicaux.</p>
        <div class="actions">
            <a class="button" href="${pageContext.request.contextPath}/login">Se connecter</a>
            <a class="button secondary" href="${pageContext.request.contextPath}/register">Créer un compte patient</a>
        </div>
    </main>
</body>
</html>
