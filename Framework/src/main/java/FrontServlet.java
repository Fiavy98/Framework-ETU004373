package main.java;

import ControllerPerso.Authorize;
import ControllerPerso.ControllerScanner;
import ControllerPerso.Json;
import ControllerPerso.Mapping;
import ControllerPerso.MappingInfo;
import ControllerPerso.ModelView;
import ControllerPerso.RoleRequired;
import ControllerPerso.UrlMethode;
import ControllerPerso.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FrontServlet extends HttpServlet {
    private final Map<UrlMethode, MappingInfo> mappingUrls = new HashMap<>();

    @Override public void init() throws ServletException {
        try {
            String webInfPath = getServletContext().getRealPath("/WEB-INF");
            for (String className : ControllerScanner.scan(webInfPath)) {
                Class<?> clazz = Thread.currentThread().getContextClassLoader().loadClass(className);
                for (Method method : clazz.getDeclaredMethods()) {
                    Mapping mapping = method.getAnnotation(Mapping.class);
                    if (mapping != null) mappingUrls.put(new UrlMethode(mapping.value(), mapping.method().toUpperCase()), new MappingInfo(className, method));
                }
            }
        } catch (Exception e) { throw new ServletException("Erreur init mappings", e); }
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { dispatch(req, resp, "GET"); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { dispatch(req, resp, "POST"); }
    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { dispatch(req, resp, "PUT"); }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { dispatch(req, resp, "DELETE"); }

    private void dispatch(HttpServletRequest req, HttpServletResponse resp, String verb) throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null) path = req.getServletPath();
        String route = path == null || path.equals("/") ? "" : (path.startsWith("/") ? path.substring(1) : path);
        boolean legacyApp = route.equals("app") || route.startsWith("app/");
        if (route.startsWith("app/")) route = route.substring(4);
        else if (route.equals("app")) route = "";
        if (legacyApp && route.isEmpty()) route = "__mappings__";
        if (route.startsWith("patients/")) route = route.substring(9);
        if (req.getServletPath().equals("/app") || req.getServletPath().startsWith("/app/") || route.startsWith("app/")) {
            if (route.isEmpty()) route = "__mappings__";
        }
        MappingInfo info = mappingUrls.get(new UrlMethode(route, verb));
        if (info == null) { resp.sendError(404, "Route inconnue"); return; }
        if (requiresAuth(info) && !authenticated(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        if (authenticated(req)) resp.setHeader("Cache-Control", "no-store, private");
        if (!hasRequiredRole(info, req)) { resp.sendError(authenticated(req) ? 403 : 401, "Accès refusé"); return; }
        if ("POST".equals(verb) && requiresAuth(info) && authenticated(req)) {
            HttpSession session = req.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute("_csrf");
            String supplied = req.getParameter("_csrf");
            if (expected == null || supplied == null || !java.security.MessageDigest.isEqual(expected.getBytes(java.nio.charset.StandardCharsets.UTF_8), supplied.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Jeton de formulaire invalide"); return;
            }
        }
        execute(info, req, resp);
    }

    private boolean requiresAuth(MappingInfo info) throws ServletException {
        try {
            Class<?> c = Thread.currentThread().getContextClassLoader().loadClass(info.getClassName());
            return c.isAnnotationPresent(Authorize.class) || info.getMethod().isAnnotationPresent(Authorize.class)
                    || c.isAnnotationPresent(RoleRequired.class) || info.getMethod().isAnnotationPresent(RoleRequired.class);
        } catch (ClassNotFoundException e) { throw new ServletException(e); }
    }
    private boolean authenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("user") instanceof User;
    }
    private boolean hasRequiredRole(MappingInfo info, HttpServletRequest req) throws ServletException {
        try {
            Class<?> c = Thread.currentThread().getContextClassLoader().loadClass(info.getClassName());
            RoleRequired classRule = c.getAnnotation(RoleRequired.class), methodRule = info.getMethod().getAnnotation(RoleRequired.class);
            if (classRule == null && methodRule == null) return true;
            HttpSession session = req.getSession(false);
            if (session == null || !(session.getAttribute("user") instanceof User)) return false;
            User user = (User) session.getAttribute("user");
            if (classRule != null) for (String role : classRule.value()) if (!user.hasRole(role)) return false;
            if (methodRule != null) for (String role : methodRule.value()) if (!user.hasRole(role)) return false;
            return true;
        } catch (ClassNotFoundException e) { throw new ServletException(e); }
    }
    private void execute(MappingInfo info, HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Class<?> c = Thread.currentThread().getContextClassLoader().loadClass(info.getClassName());
            Object instance = c.getDeclaredConstructor().newInstance();
            Method method = info.getMethod(); Class<?>[] types = method.getParameterTypes(); Object[] args = new Object[types.length];
            for (int i = 0; i < types.length; i++) {
                if (types[i] == HttpServletRequest.class) args[i] = req;
                else if (types[i] == HttpServletResponse.class) args[i] = resp;
                else throw new ServletException("Paramètre contrôleur non pris en charge : " + types[i].getName());
            }
            Object result = method.invoke(instance, args);
            if (method.isAnnotationPresent(Json.class)) {
                resp.setContentType("application/json; charset=UTF-8");
                if (result != null) resp.getWriter().print(toJson(result));
            } else if (result instanceof ModelView) {
                ModelView mv = (ModelView) result;
                for (Map.Entry<String,Object> entry : mv.getData().entrySet()) req.setAttribute(entry.getKey(), entry.getValue());
                req.getRequestDispatcher("/WEB-INF/views/" + mv.getViewName() + ".jsp").forward(req, resp);
            } else if (result instanceof String) {
                resp.setContentType("text/html; charset=UTF-8"); resp.getWriter().print(result);
            }
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause(); getServletContext().log("Erreur contrôleur", cause);
            if (!resp.isCommitted()) resp.sendError(500, "Erreur lors du traitement de la requête");
        } catch (ServletException e) { throw e; }
        catch (Exception e) { throw new ServletException("Erreur contrôleur", e); }
    }
    private String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof String || value instanceof Character) return "\"" + escape(value.toString()) + "\"";
        if (value instanceof Iterable<?>) { StringBuilder b = new StringBuilder("["); for (Object o : (Iterable<?>) value) { if (b.length() > 1) b.append(','); b.append(toJson(o)); } return b.append(']').toString(); }
        if (value instanceof Map<?,?>) { StringBuilder b = new StringBuilder("{"); for (Map.Entry<?,?> e : ((Map<?,?>) value).entrySet()) { if (b.length() > 1) b.append(','); b.append(toJson(String.valueOf(e.getKey()))).append(':').append(toJson(e.getValue())); } return b.append('}').toString(); }
        Map<String,Object> fields = new java.util.LinkedHashMap<>();
        try { for (Method m : value.getClass().getMethods()) if (m.getName().startsWith("get") && m.getParameterCount() == 0 && !m.getName().equals("getClass")) fields.put(Character.toLowerCase(m.getName().charAt(3)) + m.getName().substring(4), m.invoke(value)); }
        catch (Exception e) { throw new IllegalArgumentException("Objet non sérialisable", e); }
        return toJson(fields);
    }
    private String escape(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t"); }
}
