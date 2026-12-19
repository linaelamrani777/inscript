package ma.ensaf.inscript.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/etudiant/dossier")
public class DossierServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String cne = (String) session.getAttribute("cne");

        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        Etudiant etudiant = donnees.etudiant(cne);

        String flash = (String) session.getAttribute("flash");
        if (flash != null) {
            request.setAttribute("flash", flash);
            session.removeAttribute("flash");
        }

        @SuppressWarnings("unchecked")
        List<String> panier = (List<String>) session.getAttribute("panier");
        int nbPanier = (panier == null) ? 0 : panier.size();

        AtomicInteger compteur = (AtomicInteger) getServletContext().getAttribute("connectes");
        int connectes = (compteur == null) ? 1 : compteur.get();

        request.setAttribute("etudiant", etudiant);
        request.setAttribute("inscriptions", donnees.inscriptionsDe(cne));
        request.setAttribute("nbPanier", nbPanier);
        request.setAttribute("connectes", connectes);

        request.getRequestDispatcher("/WEB-INF/vues/dossier.jsp").forward(request, response);
    }
}