package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.InscriptionRefusee;

import java.io.IOException;

@WebServlet("/etudiant/inscription")
public class InscriptionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String cne = (String) session.getAttribute("cne");
        String code = request.getParameter("code");

        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        if (code != null && !code.isBlank()) {
            try {
                donnees.inscrire(cne, code);
                session.setAttribute("flash", "Inscription validée pour le module " + code + ".");
            } catch (InscriptionRefusee e) {
                session.setAttribute("flash", "Inscription refusée : " + e.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
    }
}