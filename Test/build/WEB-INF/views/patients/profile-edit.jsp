<%@ page contentType="text/html; charset=UTF-8" import="patients.Html,java.util.Map" %>
<%
    Map p = (Map) request.getAttribute("profile");
%>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Modifier mon profil</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="wide">
        <a href="${pageContext.request.contextPath}/profile">← Retour à mes informations</a>
        <p class="eyebrow">ESPACE PATIENT</p>
        <h1>Modifier mes informations</h1>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Html.escape(request.getAttribute("error")) %></p>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/profile/edit">
            <input type="hidden" name="_csrf" value="${csrf}">

            <div class="grid">
                <label for="nom">Nom
                    <input id="nom" name="nom" required maxlength="100" value="<%= Html.escape(p.get("nom")) %>">
                </label>
                <label for="prenom">Prénom
                    <input id="prenom" name="prenom" required maxlength="100" value="<%= Html.escape(p.get("prenom")) %>">
                </label>
                <label for="date_naissance">Date de naissance
                    <input id="date_naissance" type="date" name="date_naissance" value="<%= Html.escape(p.get("date_naissance")) %>">
                </label>
                <label for="sexe">Sexe
                    <select id="sexe" name="sexe">
                        <option value="">Non renseigné</option>
                        <option value="F" <%= "F".equals(p.get("sexe")) ? "selected" : "" %>>Femme</option>
                        <option value="M" <%= "M".equals(p.get("sexe")) ? "selected" : "" %>>Homme</option>
                        <option value="AUTRE" <%= "AUTRE".equals(p.get("sexe")) ? "selected" : "" %>>Autre</option>
                    </select>
                </label>
                <label for="telephone">Téléphone
                    <input id="telephone" name="telephone" maxlength="20" value="<%= Html.escape(p.get("telephone")) %>">
                </label>
                <label for="email">Email
                    <input id="email" type="email" name="email" required maxlength="150" value="<%= Html.escape(p.get("email")) %>">
                </label>
            </div>

            <label for="adresse">Adresse
                <textarea id="adresse" name="adresse" rows="3"><%= Html.escape(p.get("adresse")) %></textarea>
            </label>

            <label for="mot_de_passe">Nouveau mot de passe
                <small>Laisser vide pour conserver le mot de passe actuel.</small>
                <input id="mot_de_passe" type="password" name="mot_de_passe" minlength="10" autocomplete="new-password">
            </label>

            <button type="submit">Enregistrer les modifications</button>
        </form>
    </main>
</body>
</html>
