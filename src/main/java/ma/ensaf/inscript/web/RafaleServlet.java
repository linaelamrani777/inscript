package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.InscriptionRefusee;
import ma.ensaf.inscript.outils.Rafale;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/rafale")
public class RafaleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String ctx = request.getContextPath();

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Mode Rafale</title></head><body>");
        out.println("<h1>Mode Rafale : Inscriptions en masse</h1>");

        out.println("<form action='" + ctx + "/rafale' method='post'>");
        out.println("<label for='demandes'>Saisir les demandes (une par ligne, format: <code>CNE CODE_MODULE</code>) :</label><br>");
        out.println("<textarea name='demandes' id='demandes' rows='10' cols='50'>");
        out.println("D130000101 M231\nD130000101 M232\nD130000103 M231\nD130000104 M231\nD130000102 M311");
        out.println("</textarea><br><br>");
        out.println("<input type='submit' value='Lancer la rafale'>");
        out.println("</form>");

        out.println("<p><a href='" + ctx + "/modules'>Catalogue des modules</a> | <a href='" + ctx + "/etudiants'>Liste des étudiants</a></p>");

        out.println("<hr><p><small>Requête : GET " + Html.echapper(request.getRequestURI())
                + " | servletPath=" + Html.echapper(request.getServletPath())
                + " | pathInfo=" + Html.echapper(request.getPathInfo())
                + " | queryString=" + Html.echapper(request.getQueryString())
                + "</small></p>");

        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String ctx = request.getContextPath();

        String texteDemandes = request.getParameter("demandes");

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Résultat Rafale</title></head><body>");
        out.println("<h1>Résultat du traitement en rafale</h1>");

        if (texteDemandes != null && !texteDemandes.trim().isEmpty()) {
            List<Rafale.Demande> demandes = Rafale.parse(texteDemandes);

            long debut = System.currentTimeMillis();
            out.println("<ul>");
            for (Rafale.Demande d : demandes) {
                try {
                    donnees.inscrire(d.cne(), d.codeModule());
                    out.println("<li style='color:green;'>OK : " + Html.echapper(d.cne()) + " &rarr; " + Html.echapper(d.codeModule()) + "</li>");
                } catch (InscriptionRefusee ex) {
                    out.println("<li style='color:red;'>Échec : " + Html.echapper(d.cne()) + " &rarr; " + Html.echapper(d.codeModule()) + " (" + Html.echapper(ex.getMessage()) + ")</li>");
                }
            }
            out.println("</ul>");
            long drom = System.currentTimeMillis() - debut;

            out.println("<p><strong>Temps d'exécution total :</strong> " + drom + " ms</p>");
        } else {
            out.println("<p style='color:orange;'>Aucune demande soumise.</p>");
        }

        out.println("<p><a href='" + ctx + "/rafale'>&laquo; Nouvelle rafale</a> | <a href='" + ctx + "/modules'>Catalogue des modules</a></p>");

        out.println("<hr><p><small>Requête : POST " + Html.echapper(request.getRequestURI())
                + " | servletPath=" + Html.echapper(request.getServletPath())
                + " | pathInfo=" + Html.echapper(request.getPathInfo())
                + " | queryString=" + Html.echapper(request.getQueryString())
                + "</small></p>");

        out.println("</body></html>");
    }
}