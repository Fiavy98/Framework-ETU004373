<%@ page contentType="text/html; charset=UTF-8" import="patients.Html,java.util.Map" %>
<%
    Map p = (Map) request.getAttribute("patient");
    String qrImage = (String) request.getAttribute("qrImage");
%>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Détails du patient</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="wide">
        <a href="${pageContext.request.contextPath}/patients">← Liste des patients</a>
        <header>
            <div>
                <p class="eyebrow">ESPACE MÉDECIN</p>
                <h1><%= Html.escape(p.get("prenom")) %> <%= Html.escape(p.get("nom")) %></h1>
            </div>
        </header>

        <section class="panel">
            <h2>Informations personnelles</h2>
            <div class="grid">
                <p><b>Nom</b><br><%= Html.escape(p.get("nom")) %></p>
                <p><b>Prénom</b><br><%= Html.escape(p.get("prenom")) %></p>
                <p><b>Date de naissance</b><br><%= Html.escape(p.get("date_naissance")) %></p>
                <p><b>Sexe</b><br><%= Html.escape(p.get("sexe")) %></p>
                <p><b>Téléphone</b><br><%= Html.escape(p.get("telephone")) %></p>
                <p><b>Adresse</b><br><%= Html.escape(p.get("adresse")) %></p>
                <p><b>Email</b><br><%= Html.escape(p.get("email")) %></p>
            </div>
        </section>

        <section class="panel qr-panel">
            <h2>QR Code du patient</h2>
            <% if (qrImage != null) { %>
                <img class="patient-qr" src="<%= qrImage %>" alt="QR Code de <%= Html.escape(p.get("prenom")) %> <%= Html.escape(p.get("nom")) %>">
                <p class="muted">Scannez ce code avec un téléphone. L’API demandera une authentification médecin.</p>
            <% } else { %>
                <p class="muted">QR Code indisponible pour ce patient. <%= Html.escape(request.getAttribute("qrError")) %></p>
            <% } %>
        </section>

        <div class="actions">
            <a class="button secondary" href="${pageContext.request.contextPath}/patient/medical?id=<%= Html.escape(p.get("id")) %>">Consulter le dossier médical</a>
        </div>
    </main>
</body>
</html>
