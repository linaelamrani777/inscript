package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.outils.Page;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet({"/connexion", "/login"})
public class ConnexionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        afficherFormulaire(request, response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String identifiant = request.getParameter("identifiant");
        String motDePasse = request.getParameter("motDePasse");

        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");

        if (donnees == null) {
            afficherFormulaire(request, response, "Erreur technique : données non initialisées.");
            return;
        }

        // 1. Cas administrateur
        if (donnees.estAdmin(identifiant, motDePasse)) {
            HttpSession session = request.getSession();
            request.changeSessionId();
            session.removeAttribute("cne");
            session.removeAttribute("etudiant");
            session.removeAttribute("panier");
            session.setAttribute("role", "admin");
            session.setAttribute("admin", identifiant);
            response.sendRedirect(request.getContextPath() + "/admin/inscrits");
            return;
        }

        // 2. Cas étudiant
        Etudiant etudiant = donnees.connecter(identifiant, motDePasse);
        if (etudiant != null) {
            HttpSession session = request.getSession();
            request.changeSessionId();
            session.removeAttribute("admin");
            session.removeAttribute("panier");
            session.setAttribute("cne", etudiant.getCne());
            session.setAttribute("etudiant", etudiant);
            session.setAttribute("role", "etudiant");
            response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
            return;
        }

        // 3. Échec : réaffichage direct sans redirection
        afficherFormulaire(request, response, "CNE ou mot de passe incorrect");
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, String erreur)
            throws ServletException, IOException {
        Page.debut(request, response, "Connexion");
        PrintWriter out = response.getWriter();

        if (erreur != null) {
            out.println("<p style=\"color:#dc2626; font-weight:500;\">" + Page.echapper(erreur) + "</p>");
        }
        out.println("<form method=\"post\" action=\"" + request.getContextPath() + "/connexion\" style=\"max-width:400px;\">");
        out.println("  <p><label>Identifiant (CNE ou admin) :<br>");
        out.println("    <input type=\"text\" name=\"identifiant\" required style=\"width:100%; padding:7px; margin-top:4px; border:1px solid #cbd5e1; border-radius:5px;\"></label></p>");
        out.println("  <p><label>Mot de passe :<br>");
        out.println("    <input type=\"password\" name=\"motDePasse\" required style=\"width:100%; padding:7px; margin-top:4px; border:1px solid #cbd5e1; border-radius:5px;\"></label></p>");
        out.println("  <button type=\"submit\" class=\"btn\">Se connecter</button>");
        out.println("</form>");

        Page.fin(request, response);
    }
}