<%@ page contentType="text/html; charset=UTF-8" import="patients.Html,java.util.Map" %>
<%
    Map p = (Map) request.getAttribute("patient");
    Map d = (Map) request.getAttribute("dossier");
%>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Dossier patient</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="wide">
        <a href="${pageContext.request.contextPath}/patients">← Liste des patients</a>

        <header>
            <div>
                <p class="eyebrow">DOSSIER PATIENT</p>
                <h1><%= Html.escape(p.get("prenom")) %> <%= Html.escape(p.get("nom")) %></h1>
            </div>
        </header>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Html.escape(request.getAttribute("error")) %></p>
        <% } %>
        <% if ("1".equals(request.getParameter("saved"))) { %>
            <p class="success">Dossier médical enregistré.</p>
        <% } %>

        <section class="panel">
            <h2>Informations personnelles</h2>
            <div class="grid">
                <p><b>Email</b><br><%= Html.escape(p.get("email")) %></p>
                <p><b>Date de naissance</b><br><%= Html.escape(p.get("date_naissance")) %></p>
                <p><b>Sexe</b><br><%= Html.escape(p.get("sexe")) %></p>
                <p><b>Téléphone</b><br><%= Html.escape(p.get("telephone")) %></p>
                <p><b>Adresse</b><br><%= Html.escape(p.get("adresse")) %></p>
            </div>
        </section>

        <section class="panel">
            <h2>Dossier médical</h2>
            <% if (!d.isEmpty()) { %>
                <p><b>Groupe sanguin :</b> <%= Html.escape(d.get("groupe_sanguin")) %></p>
                <p><b>Allergies :</b><br><%= Html.escape(d.get("allergies")) %></p>
                <p><b>Antécédents médicaux :</b><br><%= Html.escape(d.get("antecedents_medicaux")) %></p>
                <p class="muted">
                    Mis à jour par Dr <%= Html.escape(d.get("medecin_prenom")) %>
                    <%= Html.escape(d.get("medecin_nom")) %>
                </p>
            <% } else { %>
                <p class="muted">Aucun dossier médical pour ce patient.</p>
            <% } %>

            <h3><%= d.isEmpty() ? "Créer" : "Mettre à jour" %> le dossier médical</h3>
            <form method="post" action="${pageContext.request.contextPath}/dossier">
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="patient_id" value="<%= Html.escape(p.get("id")) %>">

                <label for="groupe_sanguin">Groupe sanguin
                    <select id="groupe_sanguin" name="groupe_sanguin" required>
                        <option value="">Choisir</option>
                        <% for (String blood : new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Inconnu"}) { %>
                            <option <%= blood.equals(d.get("groupe_sanguin")) ? "selected" : "" %>><%= blood %></option>
                        <% } %>
                    </select>
                </label>

                <label for="allergies">Allergies
                    <textarea id="allergies" name="allergies" rows="3"><%= Html.escape(d.get("allergies")) %></textarea>
                </label>

                <label for="antecedents_medicaux">Antécédents médicaux
                    <textarea id="antecedents_medicaux" name="antecedents_medicaux" rows="4"><%= Html.escape(d.get("antecedents_medicaux")) %></textarea>
                </label>

                <button type="submit">Enregistrer le dossier</button>
            </form>
        </section>
    </main>
</body>
</html>
