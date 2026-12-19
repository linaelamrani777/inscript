package ma.ensaf.inscript.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/maintenance")
public class MaintenanceServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletContext ctx = getServletContext();
        boolean actuelle = Boolean.TRUE.equals(ctx.getAttribute("maintenance"));
        ctx.setAttribute("maintenance", !actuelle);
        resp.sendRedirect(req.getContextPath() + "/admin/inscrits");
    }
}