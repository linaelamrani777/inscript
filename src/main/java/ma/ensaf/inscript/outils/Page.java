package ma.ensaf.inscript.outils;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class Page {

    private Page() {
    }

    public static void debut(HttpServletRequest req, HttpServletResponse resp, String titre)
            throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        req.setAttribute("titre", titre);
        req.getRequestDispatcher("/fragments/entete").include(req, resp);
    }

    public static void fin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/fragments/pied").include(req, resp);
    }

    public static String echapper(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}