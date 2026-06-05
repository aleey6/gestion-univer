package ma.dev.gestionuniversite.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtre REST-only — plus de redirection HTML vers /login.
 * Svelte gère la navigation côté client.
 * Ce filtre protège uniquement les routes /api/*.
 */
public class AuthFilter implements Filter {

    // Ressources statiques Svelte + login API = publics
    private static final String[] PUBLIC = {
            "/api/auth/login",
            "/assets/",
            "/favicon",
            "/_app/",
            "/index.html",
    };

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;
        String              uri      = request.getRequestURI();

        // 1. Ressources statiques et login → toujours autorisés
        if (isPublic(uri)) {
            chain.doFilter(req, res);
            return;
        }

        // 2. Toutes les routes non-API (fichiers Svelte, index.html...) → passer
        if (!uri.startsWith("/api/")) {
            chain.doFilter(req, res);
            return;
        }

        // 3. Routes /api/* → vérifier session
        HttpSession session   = request.getSession(false);
        boolean     loggedIn  = session != null &&
                                session.getAttribute("connectedUser") != null;

        if (!loggedIn) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Non authentifié\",\"code\":401}");
            return;
        }

        // 4. Contrôle rôle sur les routes sensibles
        String role = (String) session.getAttribute("userRole");

        if (uri.startsWith("/api/admin/") && !"ADMIN".equals(role)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Accès refusé\",\"code\":403}");
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean isPublic(String uri) {
        for (String p : PUBLIC) if (uri.contains(p)) return true;
        return false;
    }
}
