<%@ page contentType="text/html; charset=UTF-8" import="patients.Html,java.util.Map" %>
<%
    Map p = (Map) request.getAttribute("profile");
%>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Mon profil</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="wide">
        <header>
            <div>
                <p class="eyebrow">ESPACE PATIENT</p>
                <h1>Mes informations personnelles</h1>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/logout">
                <input type="hidden" name="_csrf" value="${csrf}">
                <button class="secondary" type="submit">Déconnexion</button>
            </form>
        </header>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Html.escape(request.getAttribute("error")) %></p>
        <% } %>
        <% if ("1".equals(request.getParameter("updated"))) { %>
            <p class="success">Vos informations ont été mises à jour.</p>
        <% } %>

        <section class="panel">
            <h2>Profil du patient</h2>
            <div class="grid">
                <p><b>Numéro patient</b><br><%= Html.escape(p.get("id")) %></p>
                <p><b>Nom</b><br><%= Html.escape(p.get("nom")) %></p>
                <p><b>Prénom</b><br><%= Html.escape(p.get("prenom")) %></p>
                <p><b>Date de naissance</b><br><%= Html.escape(p.get("date_naissance")) %></p>
                <p><b>Sexe</b><br><%= Html.escape(p.get("sexe")) %></p>
                <p><b>Téléphone</b><br><%= Html.escape(p.get("telephone")) %></p>
                <p><b>Email</b><br><%= Html.escape(p.get("email")) %></p>
                <p><b>Adresse</b><br><%= Html.escape(p.get("adresse")) %></p>
            </div>

            <div class="actions">
                <a class="button" href="${pageContext.request.contextPath}/profile/edit">Modifier mes informations</a>
            </div>
        </section>

        <section class="danger">
            <h2>Supprimer mon compte</h2>
            <p>Cette action supprime définitivement votre compte et les informations qui lui sont associées.</p>
            <form method="post" action="${pageContext.request.contextPath}/account/delete"
                  onsubmit="return confirm('Supprimer définitivement votre compte ?')">
                <input type="hidden" name="_csrf" value="${csrf}">
                <button class="danger-button" type="submit">Supprimer mon compte</button>
            </form>
        </section>
    </main>
</body>
</html>
