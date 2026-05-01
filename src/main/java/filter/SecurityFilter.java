package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/livres", "/livres/*", "/emprunts", "/emprunts/*", "/mesEmprunts", "/mesEmprunts/*", "/admin/*"})
public class SecurityFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String context = req.getContextPath();

        // Allow access to login page/servlet
        if (uri.equals(context + "/login") || uri.equals(context + "/login.jsp")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            // not authenticated -> redirect to login
            resp.sendRedirect(context + "/login");
            return;
        }

        String role = (String) session.getAttribute("role");
        if (role == null) role = "user";

        String action = req.getParameter("action");
        String servletPath = req.getServletPath();

        // Protect admin paths: only role 'admin' can access /admin/*
        if (servletPath != null && servletPath.startsWith("/admin")) {
            if (!"admin".equals(role)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Zone réservée aux administrateurs");
                return;
            }
        }

        // Only protect admin actions on /livres
        if (servletPath != null && servletPath.startsWith("/livres")) {
            boolean isAdminAction = "POST".equalsIgnoreCase(req.getMethod())
                    || "delete".equals(action)
                    || "edit".equals(action);
            if (isAdminAction && !"admin".equals(role)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Action réservée à l'admin");
                return;
            }
        }

        // proceed
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
