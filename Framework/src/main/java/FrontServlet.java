package main.java;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
<<<<<<< HEAD
import jakarta.servlet.http.HttpSession;
=======

>>>>>>> feature/Sprint-6
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ControllerPerso.Authorize;
import ControllerPerso.ControllerScanner;
import ControllerPerso.Mapping;
import ControllerPerso.MappingInfo;
import ControllerPerso.ModelView;
import ControllerPerso.UrlMethode;

<<<<<<< HEAD
import ControllerPerso.RoleRequired;
import ControllerPerso.User;

public class FrontServlet extends HttpServlet {

    private final Map<UrlMethode, MappingInfo> mappingUrls = new HashMap<>();

=======
import ControllerPerso.Json;


public class FrontServlet extends HttpServlet {
    private Map<UrlMethode, MappingInfo> mappingUrls = new HashMap<>();


>>>>>>> feature/Sprint-6
    @Override
    public void init() throws ServletException {

        try {
<<<<<<< HEAD
            String webInfPath = getServletContext().getRealPath("/WEB-INF");
            List<String> controllerNames = ControllerScanner.scan(webInfPath);
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

            for (String className : controllerNames) {
                Class<?> clazz = classLoader.loadClass(className);
                for (Method method : clazz.getDeclaredMethods()) {
                    if (method.isAnnotationPresent(Mapping.class)) {
                        Mapping ann = method.getAnnotation(Mapping.class);
                        UrlMethode cle = new UrlMethode(ann.value(), ann.method());
                        mappingUrls.put(cle, new MappingInfo(className, method));
=======
            String webInfPath =
                    getServletContext().getRealPath("/WEB-INF");

            List<String> controllerNames =
                    ControllerScanner.scan(webInfPath);

            ClassLoader classLoader =
                    Thread.currentThread().getContextClassLoader();


            for (String className : controllerNames) {

                Class<?> clazz =
                        classLoader.loadClass(className);

                for (Method method : clazz.getDeclaredMethods()) {

                    if (method.isAnnotationPresent(Mapping.class)) {

                        Mapping ann =
                                method.getAnnotation(Mapping.class);

>>>>>>> feature/Sprint-6

                        UrlMethode cle = new UrlMethode(ann.value(),ann.method());

                        mappingUrls.put(cle,new MappingInfo(
                                        className,
                                        method
                                )
                        );


                        System.out.println(
                                "Mapping enregistré : ["
                                + ann.method()
                                + "] "
                                + ann.value()
                                + " → "
                                + className
                        );
                    }
                }
            }

        } catch (Exception e) {

            throw new ServletException(
                    "Erreur init mappings",
                    e
            );
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        traiter(request, response, "GET");
    }

<<<<<<< HEAD
=======

>>>>>>> feature/Sprint-6
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        traiter(request, response, "POST");
    }

<<<<<<< HEAD
    private void traiter(HttpServletRequest request, HttpServletResponse response,
                         String httpMethod) throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        String urlDemandee = (pathInfo != null && pathInfo.length() > 1)
                ? pathInfo.substring(1)
                : "";

        String requestUrl = request.getRequestURL().toString();
        String contextPath = request.getContextPath();
        String baseUrl = requestUrl.substring(0,
                requestUrl.indexOf(contextPath) + contextPath.length()) + "/";

        UrlMethode cle = new UrlMethode(urlDemandee, httpMethod);

        if (urlDemandee.isEmpty()) {
            response.setContentType("text/html; charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<html><body style='font-family: Arial; margin: 30px;'>");
            afficherTableau(out, baseUrl, null);
            out.println("<br><hr>");
            out.println("<p><a href='" + baseUrl + "'>Retour accueil</a></p>");
            out.println("</body></html>");
            return;
        }

        if (!mappingUrls.containsKey(cle)) {
            response.setContentType("text/html; charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<html><body style='font-family: Arial; margin: 30px;'>");
            afficherErreur(out, baseUrl, urlDemandee, httpMethod);
            out.println("<br><hr>");
            out.println("<p><a href='" + baseUrl + "'>Retour accueil</a></p>");
            out.println("</body></html>");
            return;
        }

        MappingInfo info = mappingUrls.get(cle);

        if (requiresAuthentication(info, request) && !isAuthenticated(request)) {
            response.sendRedirect(buildLoginUrl(request));
            return;
        }

        // Verifier role
        if (!hasRequiredRole(info, request)) {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("user") == null) {
                response.sendRedirect(buildLoginUrl(request));
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Accès refusé : rôle insuffisant.");
            }
        
            return;
        }

        executerMethode(info, request, response);
    }

    private void afficherTableau(PrintWriter out, String baseUrl, String urlActive) {
=======

private void traiter(
        HttpServletRequest request,
        HttpServletResponse response,
        String httpMethod)
        throws ServletException, IOException {

    String pathInfo = request.getPathInfo();

    String urlDemandee =
            (pathInfo != null && pathInfo.length() > 1)
            ? pathInfo.substring(1)
            : "";

    String requestUrl = request.getRequestURL().toString();

    String contextPath = request.getContextPath();

    String baseUrl =requestUrl.substring(0,
                requestUrl.indexOf(contextPath)
                + contextPath.length()
            )
            + "/";

    UrlMethode cle = new UrlMethode(urlDemandee,httpMethod);

    if (mappingUrls.containsKey(cle)) {

        MappingInfo info = mappingUrls.get(cle);

        if (info.getMethod().isAnnotationPresent(Json.class)) {
            response.setContentType(
                    "application/json; charset=UTF-8"
            );


            executerMethode(info,request,response);

            return;
        }
    }

    // RÉPONSE HTML NORMALE
    response.setContentType( "text/html; charset=UTF-8" );

    PrintWriter out = response.getWriter();

    // PAGE HTML
    out.println(
            "<html><body "
            + "style='font-family: Arial; margin: 30px;'>"
    );

    // CAS 1 : URL VIDE

    if (urlDemandee.isEmpty()) {
        afficherTableau(out,baseUrl,null);

    // CAS 2 : URL EXISTANTE
    } else if (mappingUrls.containsKey(cle)) {

        MappingInfo info = mappingUrls.get(cle);
        executerMethode(info,request,response);

    // CAS 3 : URL INEXISTANTE
    } else {

        afficherErreur(out,baseUrl,urlDemandee,httpMethod);
    }

    // LIEN RETOUR
    out.println("<br><hr>");
    out.println(
            "<p><a href='"
            + baseUrl
            + "'>Retour accueil</a></p>"
    );

    out.println("</body></html>");
}

    // AFFICHER LE TABLEAU DES MAPPINGS====
    private void afficherTableau(
            PrintWriter out,
            String baseUrl,
            String urlActive) {

>>>>>>> feature/Sprint-6
        out.println("<h2>Tableau des Mappings</h2>");

        out.println(
                "<table border='1' cellpadding='10' "
                + "style='border-collapse:collapse;'>"
        );

        out.println("<tr style='background:#f2f2f2'>");
        out.println(
                "<th>URL</th>"
                + "<th>HTTP</th>"
                + "<th>Classe</th>"
                + "<th>Méthode</th>"
        );

        out.println("</tr>");

        // Parcourir tous les mappings
        for (Map.Entry<UrlMethode, MappingInfo> entry : mappingUrls.entrySet()) {
            String urlComplete = baseUrl + entry.getKey().getUrl();
<<<<<<< HEAD
            String style = entry.getKey().getUrl().equals(urlActive)
                    ? "style='background:#e8f5e9; font-weight:bold;'" : "";

            out.println("<tr " + style + ">" );
            out.println("  <td><a href='" + urlComplete + "'>" + urlComplete + "</a></td>");
            out.println("  <td>" + entry.getKey().getHttpMethod() + "</td>");
            out.println("  <td>" + entry.getValue().getClassName() + "</td>");
            out.println("  <td>" + entry.getValue().getMethod().getName() + "()</td>");
=======

            // Savoir si cette URL est active
            String style =
                    entry.getKey()
                            .getUrl()
                            .equals(urlActive)
                    ?
                    "style='background:#e8f5e9; "
                    + "font-weight:bold;'"
                    :
                    "";

            out.println("<tr " + style + ">");
            out.println(
                    "<td><a href='"
                    + urlComplete
                    + "'>"
                    + urlComplete
                    + "</a></td>"
            );

            out.println(
                    "<td>"
                    + entry.getKey().getHttpMethod()
                    + "</td>"
            );

            out.println(
                    "<td>"
                    + entry.getValue().getClassName()
                    + "</td>"
            );

            out.println(
                    "<td>"
                    + entry.getValue()
                            .getMethod()
                            .getName()
                    + "()</td>"
            );

>>>>>>> feature/Sprint-6
            out.println("</tr>");
        }

        out.println("</table>");
    }

   //  Execute meth du controlleur
    private void executerMethode( MappingInfo info,HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        try {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            Class<?> clazz = cl.loadClass(info.getClassName());
            Object instance = clazz.getDeclaredConstructor().newInstance();
<<<<<<< HEAD
            // Object result = info.getMethod().invoke(instance);


            Method methode = info.getMethod();
            Object result;

            if (methode.getParameterCount() == 0) {
                result = methode.invoke(instance);
            } else {
                Class<?>[] types = methode.getParameterTypes();
                Object[] arguments = new Object[types.length];
            
                for (int i = 0; i < types.length; i++) {
                    if (types[i] == HttpServletRequest.class) {
                        arguments[i] = request;
                    } else if (types[i] == HttpServletResponse.class) {
                        arguments[i] = response;
                    } else {
                        throw new IllegalArgumentException(
                            "Paramètre non supporté : " + types[i].getName()
                        );
                    }
                }
            
                result = methode.invoke(instance, arguments);
            }



            if (result instanceof ModelView) {
                ModelView mv = (ModelView) result;
                for (Map.Entry<String, Object> entry : mv.getData().entrySet()) {
                    request.setAttribute(entry.getKey(), entry.getValue());
                }

                String jspPath = "/WEB-INF/views/" + mv.getViewName() + ".jsp";
                request.getRequestDispatcher(jspPath).forward(request, response);
            } else if (result instanceof String) {
                response.setContentType("text/html; charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.println("<html><body style='font-family: Arial; margin: 30px;'>");
                out.println("<p>" + result + "</p>");
                out.println("</body></html>");
            } else {
=======
            Object result = info.getMethod().invoke(instance);

            if (info.getMethod().isAnnotationPresent(Json.class)) {
                response.setContentType("application/json; charset=UTF-8");

                // Récupérer le Writer
>>>>>>> feature/Sprint-6
                PrintWriter out = response.getWriter();

                out.println(toJson(result));

                return;
            }
<<<<<<< HEAD
=======

            if (result instanceof ModelView) {
                ModelView mv =
                        (ModelView) result;

                // Mettre les données dans la requête
                for (
                        Map.Entry<String, Object> entry
                        : mv.getData().entrySet()
                ) {

                    request.setAttribute(
                            entry.getKey(),
                            entry.getValue()
                    );
                }

                // Construire le chemin JSP
                String jspPath =
                        "/WEB-INF/views/"
                        + mv.getViewName()
                        + ".jsp";


                // Aller vers la JSP
                request.getRequestDispatcher(
                        jspPath
                ).forward(
                        request,
                        response
                );


            } else {


                // =================================================
                //  COMPORTEMENT POUR LES AUTRES MÉTHODES
                // =================================================

                PrintWriter out = response.getWriter();
                out.println(
                        "<p>Méthode <strong>"
                        + info.getMethod().getName()
                        + "()</strong> exécutée.</p>"
                );

                out.println(
                        "<p>Voir la console Tomcat "
                        + "pour le résultat.</p>"
                );
            }


>>>>>>> feature/Sprint-6
        } catch (Exception e) {
            throw new ServletException(
                    "Erreur exécution méthode",
                    e
            );
        }
    }

<<<<<<< HEAD
    private boolean requiresAuthentication(MappingInfo info, HttpServletRequest request) {
        if (isLoginRequest(request)) {
            return false;
        }

        try {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            Class<?> clazz = cl.loadClass(info.getClassName());
            return clazz.isAnnotationPresent(Authorize.class)
                    || info.getMethod().isAnnotationPresent(Authorize.class);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("user") != null;
    }

    private boolean isLoginRequest(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.isEmpty()) {
            return false;
        }

        String cleanedPath = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        String firstSegment = cleanedPath.split("/")[0];

        return "login".equalsIgnoreCase(firstSegment)
                || "connexion".equalsIgnoreCase(firstSegment)
                || "auth".equalsIgnoreCase(firstSegment);
    }

    private String buildLoginUrl(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String loginPath = "/app/login";
        if (contextPath == null || contextPath.isEmpty()) {
            return loginPath;
        }
        return contextPath + loginPath;
    }

    private void afficherErreur(PrintWriter out, String baseUrl,
                                 String urlDemandee, String httpMethod) {
        out.println("<h2 style='color:#c62828;'>URL Inconnue</h2>");
        out.println("<div style='background:#ffebee; padding:15px; border-left:5px solid #c62828;'>");
        out.println("L'URL <strong>" + baseUrl + urlDemandee
                + "</strong> [" + httpMethod + "] n'existe pas.");
        out.println("</div>");
        out.println("<p>URLs valides :</p><ul>");

=======
// Transformet Java en JSON
private String toJson(Object objet) {

    // CAS 1 : c'est une liste
    if (objet instanceof List) {
        List<?> liste = (List<?>) objet;
        StringBuilder json = new StringBuilder();
        json.append("[");

        boolean premier = true;

        for (Object element : liste) {
            if (!premier) {
                json.append(",");
            }
            json.append(toJson(element));

            premier = false;
        }

        json.append("]");

        return json.toString();
    }

    // CAS 2 : objet simple
    StringBuilder json = new StringBuilder();
    json.append("{");

    Method[] methods = objet.getClass().getMethods();
    boolean premier = true;

    for (Method method : methods) {
        String nom = method.getName();
        if (nom.startsWith("get") && !nom.equals("getClass")) {
            try {
                Object valeur = method.invoke(objet);
                String nomAttribut =
                    Character.toLowerCase(nom.charAt(3))
                    + nom.substring(4);

                if (!premier) {
                    json.append(",");
                }

                json.append("\"")
                    .append(nomAttribut)
                    .append("\":");

                if (valeur instanceof String) {
                    json.append("\"")
                        .append(valeur)
                        .append("\"");

                } else {
                    json.append(valeur);
                }

                premier = false;

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    json.append("}");
    return json.toString();
}

    // AFFICHER ERREUR URL====
    private void afficherErreur(
            PrintWriter out,
            String baseUrl,
            String urlDemandee,
            String httpMethod) {


        out.println(
                "<h2 style='color:#c62828;'>"
                + "URL Inconnue"
                + "</h2>"
        );

        out.println(
                "<div style='background:#ffebee; "
                + "padding:15px; "
                + "border-left:5px solid #c62828;'>"
        );

        out.println(
                "L'URL <strong>"
                + baseUrl
                + urlDemandee
                + "</strong> ["
                + httpMethod
                + "] n'existe pas."
        );

        out.println("</div>");
        out.println(
                "<p>URLs valides :</p><ul>"
        );

        // Afficher toutes les URLs connues
>>>>>>> feature/Sprint-6
        for (UrlMethode u : mappingUrls.keySet()) {
            String urlComplete = baseUrl + u.getUrl();
            out.println(
                    "<li>["
                    + u.getHttpMethod()
                    + "] "
                    + "<a href='"
                    + urlComplete
                    + "'>"
                    + urlComplete
                    + "</a></li>"
            );
        }
        out.println("</ul>");
    }



    private boolean hasRequiredRole(MappingInfo info, HttpServletRequest request) {
        Class<?> clazz;

        try {
            clazz = Thread.currentThread()
                    .getContextClassLoader()
                    .loadClass(info.getClassName());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        RoleRequired methodAnnotation = info.getMethod().getAnnotation(RoleRequired.class);
        RoleRequired classAnnotation = clazz.getAnnotation(RoleRequired.class);

        if (methodAnnotation == null && classAnnotation == null) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        Object objetUser = session.getAttribute("user");
        if (!(objetUser instanceof User)) {
            return false;
        }

        User user = (User) objetUser;
        java.util.Set<String> requiredRoles = new java.util.HashSet<>();

        if (classAnnotation != null) {
            for (String role : classAnnotation.value()) {
                requiredRoles.add(role);
            }
        }
        if (methodAnnotation != null) {
            for (String role : methodAnnotation.value()) {
                requiredRoles.add(role);
            }
        }

        for (String role : requiredRoles) {
            if (!user.hasRole(role)) {
                return false;
            }
        }

        return !requiredRoles.isEmpty();
    }
}
