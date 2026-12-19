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

@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String q = request.getParameter("q");

        if (q != null && !q.isBlank()) {
            String recherche = q.trim().toLowerCase();
            List<Module> resultats = donnees.modules().stream()
                    .filter(m -> m.getCode().toLowerCase().contains(recherche)
                            || m.getIntitule().toLowerCase().contains(recherche))
                    .toList();
            request.setAttribute("q", q.trim());
            request.setAttribute("modules", resultats);
        }

        request.getRequestDispatcher("/WEB-INF/vues/resultats.jsp").forward(request, response);
    }
}