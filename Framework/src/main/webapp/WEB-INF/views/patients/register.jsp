<%@ page contentType="text/html; charset=UTF-8" import="patients.Html" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Inscription patient</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="card">
        <a href="${pageContext.request.contextPath}/">← Accueil</a>
        <p class="eyebrow">NOUVEAU PATIENT</p>
        <h1>Créer un compte</h1>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Html.escape(request.getAttribute("error")) %></p>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <div class="grid">
                <label for="nom">Nom
                    <input id="nom" name="nom" required maxlength="100">
                </label>
                <label for="prenom">Prénom
                    <input id="prenom" name="prenom" required maxlength="100">
                </label>
                <label for="date_naissance">Date de naissance
                    <input id="date_naissance" type="date" name="date_naissance">
                </label>
                <label for="sexe">Sexe
                    <select id="sexe" name="sexe">
                        <option value="">Non renseigné</option>
                        <option value="F">Femme</option>
                        <option value="M">Homme</option>
                        <option value="AUTRE">Autre</option>
                    </select>
                </label>
                <label for="telephone">Téléphone
                    <input id="telephone" name="telephone" maxlength="20">
                </label>
                <label for="email">Email
                    <input id="email" type="email" name="email" required maxlength="150">
                </label>
            </div>

            <label for="adresse">Adresse
                <textarea id="adresse" name="adresse" rows="2"></textarea>
            </label>

            <label for="mot_de_passe">Mot de passe
                <input id="mot_de_passe" type="password" name="mot_de_passe" required minlength="10" autocomplete="new-password">
            </label>

            <button type="submit">Créer mon compte</button>
        </form>

        <p>Déjà inscrit ?
            <a href="${pageContext.request.contextPath}/login">Se connecter</a>
        </p>
    </main>
</body>
</html>
