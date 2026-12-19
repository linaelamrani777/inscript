package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet({"/etudiants", "/etudiants/*"})
public class EtudiantsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");

        String pathInfo = request.getPathInfo();
        String ctx = request.getContextPath();

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Étudiants</title></head><body>");

        // Cas 1 : Liste des étudiants (/etudiants ou /etudiants/)
        if (pathInfo == null || pathInfo.equals("/")) {
            String filiere = request.getParameter("filiere");

            if (filiere != null && !filiere.equals("GI") && !filiere.equals("GM")) {
                response.sendError(404, "Filière inconnue: " + Html.echapper(filiere));
                return;
            }

            List<Etudiant> etudiants;
            if (filiere == null) {
                etudiants = donnees.etudiants();
            } else {
                etudiants = donnees.etudiantsDe(filiere);
            }

            out.println("<h1>Liste des étudiants " + (filiere != null ? Html.echapper(filiere) : "") + "</h1>");
            out.println("<p>Filière : <a href='" + ctx + "/etudiants?filiere=GI'>GI</a> | <a href='" + ctx + "/etudiants?filiere=GM'>GM</a> | <a href='" + ctx + "/etudiants'>tous</a></p>");

            out.println("<table border='1'><tr><th>Code</th><th>Nom</th><th>Prénom</th><th>Filière</th></tr>");
            for (Etudiant e : etudiants) {
                out.println("<tr>");
                out.println("<td><a href='" + ctx + "/etudiants/" + e.getCne() + "'>" + Html.echapper(e.getCne()) + "</a></td>");
                out.println("<td>" + Html.echapper(e.getNom()) + "</td>");
                out.println("<td>" + Html.echapper(e.getPrenom()) + "</td>");
                out.println("<td>" + Html.echapper(e.getFiliere()) + "</td>");
                out.println("</tr>");
            }
            out.println("</table>");

        } else {
            // Cas 2 : Profil d'un étudiant (/etudiants/CNE)
            String cne = pathInfo.substring(1);
            Etudiant e = donnees.etudiant(cne);

            if (e == null) {
                response.sendError(404, "Étudiant inconnu " + Html.echapper(cne));
                return;
            }

            out.println("<h1>" + Html.echapper(e.getPrenom()) + " " + Html.echapper(e.getNom()) + " (" + Html.echapper(e.getCne()) + ")</h1>");
            out.println("<p>Filière : " + Html.echapper(e.getFiliere()) + "</p>");

            out.println("<h3>Modules inscrits :</h3>");
            out.println("<ul>");
            List<Module> inscriptions = donnees.inscriptionsDe(cne);
            if (inscriptions.isEmpty()) {
                out.println("<li><em>Aucun module inscrit</em></li>");
            } else {
                for (Module m : inscriptions) {
                    out.println("<li><a href='" + ctx + "/modules/" + m.getCode() + "'>" + Html.echapper(m.getCode()) + " - " + Html.echapper(m.getIntitule()) + "</a></li>");
                }
            }
            out.println("</ul>");

            out.println("<p><a href='" + ctx + "/etudiants'>&laquo; Retour à la liste des étudiants</a></p>");
        }

        // Ligne de contrôle
        out.println("<hr><p><small>Requête : GET " + Html.echapper(request.getRequestURI())
                + " | servletPath=" + Html.echapper(request.getServletPath())
                + " | pathInfo=" + Html.echapper(request.getPathInfo())
                + " | queryString=" + Html.echapper(request.getQueryString())
                + "</small></p>");

        out.println("</body></html>");
    }
}