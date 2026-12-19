package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Donnees;

import java.io.IOException;

@WebServlet("/admin/modules/supprimer")
public class SupprimerModuleServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = request.getParameter("code");
        HttpSession session = request.getSession();
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        ModuleDao moduleDao = (ModuleDao) getServletContext().getAttribute("moduleDao");

        if (code != null && !code.isBlank()) {
            if (!donnees.inscritsA(code).isEmpty()) {
                session.setAttribute("erreur", code + " a des inscrits : suppression refusée");
            } else {
                moduleDao.supprimer(code);
                session.setAttribute("flash", "Module " + code + " supprimé.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/inscrits");
    }
}