<%@ page contentType="text/html; charset=UTF-8" import="patients.Html" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Connexion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="card">
        <a href="${pageContext.request.contextPath}/">← Accueil</a>
        <p class="eyebrow">ESPACE SÉCURISÉ</p>
        <h1>Connexion</h1>

        <% if (request.getAttribute("message") != null) { %>
            <p class="success"><%= Html.escape(request.getAttribute("message")) %></p>
        <% } %>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Html.escape(request.getAttribute("error")) %></p>
        <% } %>

        <% if ("1".equals(request.getParameter("deleted"))) { %>
            <p class="success">Votre compte a été supprimé.</p>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <label for="email">Email</label>
            <input id="email" type="email" name="email" value="patient1@example.test">

            <label for="mot_de_passe">Mot de passe</label>
            <input id="mot_de_passe" type="password" name="mot_de_passe" value="DemoPatient2026!">

            <button type="submit">Se connecter</button>
        </form>

        <p>Pas encore de compte patient ?
            <a href="${pageContext.request.contextPath}/register">Créer un compte</a>
        </p>
    </main>
</body>
</html>
