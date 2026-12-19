package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.InscriptionRefusee;
import ma.ensaf.inscript.model.Module;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/etudiant/panier")
public class PanierServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");

        List<String> panier = obtenirPanier(session);
        List<Module> modules = new ArrayList<>();
        for (String code : panier) {
            Module m = donnees.module(code);
            if (m != null) {
                modules.add(m);
            }
        }

        String flash = (String) session.getAttribute("flash");
        if (flash != null) {
            request.setAttribute("flash", flash);
            session.removeAttribute("flash");
        }

        request.setAttribute("modules", modules);
        request.getRequestDispatcher("/WEB-INF/vues/panier.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String cne = (String) session.getAttribute("cne");
        String action = request.getParameter("action");
        String code = request.getParameter("code");

        List<String> panier = obtenirPanier(session);
        String ctx = request.getContextPath();

        if ("ajouter".equals(action) && code != null && !code.isBlank()) {
            if (!panier.contains(code)) {
                panier.add(code);
                session.setAttribute("flash", code + " ajouté à votre panier.");
            } else {
                session.setAttribute("flash", code + " est déjà dans votre panier.");
            }
            response.sendRedirect(ctx + "/etudiant/panier");
            return;
        }

        if ("retirer".equals(action) && code != null) {
            panier.remove(code);
            session.setAttribute("flash", code + " retiré du panier.");
            response.sendRedirect(ctx + "/etudiant/panier");
            return;
        }

        if ("valider".equals(action)) {
            Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
            int valides = 0;
            List<String> refuses = new ArrayList<>();

            for (String c : panier) {
                try {
                    donnees.inscrire(cne, c);
                    valides++;
                } catch (InscriptionRefusee e) {
                    refuses.add(e.getMessage());
                }
            }

            panier.clear();

            StringBuilder msg = new StringBuilder();
            msg.append(valides).append(" inscription(s) validée(s).");
            if (!refuses.isEmpty()) {
                msg.append(" Refusées : ").append(String.join(" ; ", refuses));
            }
            session.setAttribute("flash", msg.toString());
            response.sendRedirect(ctx + "/etudiant/dossier");
            return;
        }

        response.sendRedirect(ctx + "/etudiant/panier");
    }

    @SuppressWarnings("unchecked")
    private List<String> obtenirPanier(HttpSession session) {
        List<String> panier = (List<String>) session.getAttribute("panier");
        if (panier == null) {
            panier = new ArrayList<>();
            session.setAttribute("panier", panier);
        }
        return panier;
    }
}