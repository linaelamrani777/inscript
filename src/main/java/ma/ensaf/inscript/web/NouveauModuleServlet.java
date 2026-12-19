package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.outils.Page;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/admin/modules/nouveau")
public class NouveauModuleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        afficherFormulaire(req, resp, "", "", "", "", "", Map.of());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");

        String code = valeur(req.getParameter("code"));
        String intitule = valeur(req.getParameter("intitule"));
        String filiere = valeur(req.getParameter("filiere"));
        String semestreStr = valeur(req.getParameter("semestre"));
        String placesStr = valeur(req.getParameter("places"));

        Map<String, String> erreurs = new LinkedHashMap<>();

        if (!code.matches("[A-Z][0-9]{3}")) {
            erreurs.put("code", "Une lettre majuscule et trois chiffres (ex. M231)");
        } else if (donnees.module(code) != null) {
            erreurs.put("code", "Ce code existe déjà");
        }

        if (intitule.isEmpty()) {
            erreurs.put("intitule", "L'intitulé est obligatoire");
        }

        if (!donnees.filiereExiste(filiere)) {
            erreurs.put("filiere", "Filière inconnue");
        }

        int semestre = 0;
        try {
            semestre = Integer.parseInt(semestreStr);
            if (semestre < 1 || semestre > 10) {
                erreurs.put("semestre", "Un nombre de 1 à 10");
            }
        } catch (NumberFormatException e) {
            erreurs.put("semestre", "Un nombre de 1 à 10");
        }

        int places = -1;
        try {
            places = Integer.parseInt(placesStr);
            if (places < 0) {
                erreurs.put("places", "Un nombre positif ou nul");
            }
        } catch (NumberFormatException e) {
            erreurs.put("places", "Un nombre positif ou nul");
        }

        if (!erreurs.isEmpty()) {
            afficherFormulaire(req, resp, code, intitule, filiere, semestreStr, placesStr, erreurs);
            return;
        }

        donnees.ajouterModule(new Module(code, intitule, filiere, semestre, places));
        resp.sendRedirect(req.getContextPath() + "/modules/" + code);
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse resp,
                                    String code, String intitule, String filiere,
                                    String semestre, String places, Map<String, String> erreurs)
            throws IOException, ServletException {
        Page.debut(req, resp, "Nouveau module");
        PrintWriter out = resp.getWriter();

        if (!erreurs.isEmpty()) {
            out.println("<p style=\"color:#dc2626; font-weight:600;\">Le formulaire contient " + erreurs.size() + " erreur(s).</p>");
        }

        out.println("<form method=\"post\" action=\"" + req.getContextPath() + "/admin/modules/nouveau\">");
        champ(out, "Code", "code", code, erreurs.get("code"));
        champ(out, "Intitulé", "intitule", intitule, erreurs.get("intitule"));
        champ(out, "Filière (GI ou GM)", "filiere", filiere, erreurs.get("filiere"));
        champ(out, "Semestre", "semestre", semestre, erreurs.get("semestre"));
        champ(out, "Places", "places", places, erreurs.get("places"));
        out.println("  <button type=\"submit\" class=\"btn\">Créer</button>");
        out.println("</form>");

        Page.fin(req, resp);
    }

    private void champ(PrintWriter out, String label, String name, String val, String erreur) {
        out.println("  <p>");
        out.println("    <label>" + Page.echapper(label) + " : ");
        out.println("      <input type=\"text\" name=\"" + name + "\" value=\"" + Page.echapper(val) + "\" style=\"padding:6px 9px; border:1px solid #cbd5e1; border-radius:5px;\">");
        out.println("    </label>");
        if (erreur != null) {
            out.println("    <span style=\"color:#dc2626; margin-left:8px;\">" + Page.echapper(erreur) + "</span>");
        }
        out.println("  </p>");
    }

    private static String valeur(String s) {
        return (s == null) ? "" : s.trim();
    }
}