package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;

import java.io.IOException;

@WebServlet("/module")
public class DetailModuleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String code = request.getParameter("code");

        if (code == null || code.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Code de module manquant");
            return;
        }

        Module module = donnees.module(code);
        if (module == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module introuvable : " + code);
            return;
        }

        request.setAttribute("module", module);
        request.setAttribute("inscrits", donnees.inscritsA(module.getCode()));
        request.getRequestDispatcher("/WEB-INF/vues/detail.jsp").forward(request, response);
    }
}