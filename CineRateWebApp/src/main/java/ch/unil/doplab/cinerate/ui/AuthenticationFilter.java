package ch.unil.doplab.cinerate.ui;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {"*.xhtml"})
public class AuthenticationFilter implements Filter {

    private static final Set<String> PUBLIC_PAGES = Set.of(
            "/Home.xhtml", "/Login.xhtml", "/Register.xhtml", "/Catalogue.xhtml", "/MovieDetail.xhtml", "/ComingSoon.xhtml");

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String requestURI = req.getRequestURI();

        // Les images, le CSS et les scripts passent toujours
        if (requestURI.contains("resource")) {
            chain.doFilter(request, response);
            return;
        }

        // Est-ce que l'utilisateur est connecté ?
        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null
                && session.getAttribute("uuid") != null
                && session.getAttribute("username") != null;

        // Pages ouvertes à tout le monde, même sans compte :
        // Home, Login, Register, mais aussi le Catalogue (recherche) et la fiche d'un film.
        // Les actions (critique, watchlist) demandent toujours d'être connecté.
        String loginURI = req.getContextPath() + "/Login.xhtml";
        String path = requestURI.substring(req.getContextPath().length());
        if (path.contains(";")) {
            path = path.substring(0, path.indexOf(';'));   // enlève ";jsessionid=..."
        }
        boolean publicPage = path.equals("/") || PUBLIC_PAGES.contains(path);

        if (loggedIn || publicPage) {
            chain.doFilter(request, response);   // on laisse passer
        } else {
            res.sendRedirect(loginURI);          // sinon, retour à la connexion
        }
    }
}