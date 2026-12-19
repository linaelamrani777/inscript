package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;

import java.io.IOException;
import java.util.List;

@WebServlet("/modules")
public class ModulesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String filiere = request.getParameter("filiere");

        List<Module> modules;
        if (filiere != null && !filiere.isBlank()) {
            String f = filiere.trim().toUpperCase();
            if (!donnees.filiereExiste(f)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Filière inconnue : " + filiere);
                return;
            }
            modules = donnees.modulesDe(f);
            request.setAttribute("filiereActive", f);
        } else {
            modules = donnees.modules();
        }

        request.setAttribute("modules", modules);
        request.getRequestDispatcher("/WEB-INF/vues/modules.jsp").forward(request, response);
    }
}