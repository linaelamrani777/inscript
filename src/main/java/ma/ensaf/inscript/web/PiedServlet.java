package ma.ensaf.inscript.web;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.outils.Page;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/fragments/pied")
public class PiedServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getDispatcherType() != DispatcherType.INCLUDE) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String annee = getServletContext().getInitParameter("anneeUniversitaire");
        if (annee == null || annee.isBlank()) {
            annee = "2026-2027";
        }

        Object includeUri = req.getAttribute("jakarta.servlet.include.request_uri");
        Object forwardUri = req.getAttribute("jakarta.servlet.forward.request_uri");

        PrintWriter out = resp.getWriter();
        out.println("</main>");
        out.println("<footer>");
        out.println("  <hr style=\"border:none; border-top:1px solid #cbd5e1; margin-bottom:10px;\">");
        out.println("  <div>ENSA Fès, année " + Page.echapper(annee) + "</div>");
        out.println("  <div>Requête : " + Page.echapper(req.getMethod()) + " " + Page.echapper(req.getRequestURI())
                + " | servletPath = " + Page.echapper(String.valueOf(req.getServletPath()))
                + " | pathInfo = " + Page.echapper(String.valueOf(req.getPathInfo()))
                + " | queryString = " + Page.echapper(String.valueOf(req.getQueryString())) + "</div>");
        out.println("  <div>Fragment inclus : " + Page.echapper(String.valueOf(includeUri))
                + " | arrivé par forward depuis : " + Page.echapper(String.valueOf(forwardUri)) + "</div>");
        out.println("</footer>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}