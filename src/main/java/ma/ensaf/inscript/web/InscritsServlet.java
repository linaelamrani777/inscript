package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.outils.Page;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/admin/inscrits")
public class InscritsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String ctx = req.getContextPath();
        String code = req.getParameter("code");

        if (code != null && !code.isBlank()) {
            Module m = donnees.module(code.trim());
            if (m == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
                return;
            }

            List<Etudiant> inscrits = donnees.inscritsA(m.getCode());
            Page.debut(req, resp, "Inscrits à " + m.getCode() + " - " + m.getIntitule());
            PrintWriter out = resp.getWriter();

            if (inscrits.isEmpty()) {
                out.println("<p>Aucun étudiant inscrit à ce module.</p>");
            } else {
                out.println("<table>");
                out.println("  <thead><tr><th>CNE</th><th>Nom</th><th>Prénom</th><th>Filière</th></tr></thead>");
                out.println("  <tbody>");
                for (Etudiant e : inscrits) {
                    out.println("  <tr>");
                    out.println("    <td><strong>" + Page.echapper(e.getCne()) + "</strong></td>");
                    out.println("    <td>" + Page.echapper(e.getNom()) + "</td>");
                    out.println("    <td>" + Page.echapper(e.getPrenom()) + "</td>");
                    out.println("    <td>" + Page.echapper(e.getFiliere()) + "</td>");
                    out.println("  </tr>");
                }
                out.println("  </tbody>");
                out.println("</table>");
            }

            out.println("<p style=\"margin-top:16px;\"><a href=\"" + ctx + "/admin/inscrits\">&laquo; Retour à l'administration</a></p>");
            Page.fin(req, resp);
            return;
        }

        boolean maintenance = Boolean.TRUE.equals(getServletContext().getAttribute("maintenance"));

        Page.debut(req, resp, "Administration");
        PrintWriter out = resp.getWriter();

        out.println("<table>");
        out.println("  <thead><tr><th>Module</th><th>Inscrits</th><th>Places restantes</th></tr></thead>");
        out.println("  <tbody>");
        for (Module m : donnees.modules()) {
            int nbInscrits = donnees.inscritsA(m.getCode()).size();
            out.println("  <tr>");
            out.println("    <td><a href=\"" + ctx + "/admin/inscrits?code=" + Page.echapper(m.getCode()) + "\">" + Page.echapper(m.getCode()) + "</a></td>");
            out.println("    <td>" + nbInscrits + "</td>");
            out.println("    <td>" + m.getPlaces() + "</td>");
            out.println("  </tr>");
        }
        out.println("  </tbody>");
        out.println("</table>");

        out.println("<form method=\"post\" action=\"" + ctx + "/admin/maintenance\" style=\"margin-top:20px;\">");
        out.println("  Maintenance : <strong>" + (maintenance ? "activée" : "désactivée") + "</strong> ");
        out.println("  <button type=\"submit\" class=\"btn\">" + (maintenance ? "Désactiver" : "Activer") + "</button>");
        out.println("</form>");

        Page.fin(req, resp);
    }
}