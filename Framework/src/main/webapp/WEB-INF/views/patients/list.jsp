<%@ page contentType="text/html; charset=UTF-8" import="patients.Html,java.util.*" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width">
    <title>Patients</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/patients.css">
</head>
<body>
    <main class="wide">
        <header>
            <div>
                <p class="eyebrow">ESPACE MÉDECIN</p>
                <h1>Patients</h1>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/logout">
                <input type="hidden" name="_csrf" value="${csrf}">
                <button class="secondary" type="submit">Déconnexion</button>
            </form>
        </header>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Html.escape(request.getAttribute("error")) %></p>
        <% } %>

        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Patient</th>
                        <th>Email</th>
                        <th>Téléphone</th>
                        <th></th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Object item : (List) request.getAttribute("patients")) {
                        Map p = (Map) item;
                    %>
                        <tr>
                            <td><strong><%= Html.escape(p.get("prenom")) %> <%= Html.escape(p.get("nom")) %></strong></td>
                            <td><%= Html.escape(p.get("email")) %></td>
                            <td><%= Html.escape(p.get("telephone")) %></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/patient?id=<%= Html.escape(p.get("id")) %>">
                                    Consulter →
                                </a>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </main>
</body>
</html>
