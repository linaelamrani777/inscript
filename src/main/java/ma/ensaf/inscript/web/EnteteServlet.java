package ma.ensaf.inscript.web;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.outils.Page;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/fragments/entete")
public class EnteteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getDispatcherType() != DispatcherType.INCLUDE) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String ctx = req.getContextPath();
        String titre = (String) req.getAttribute("titre");
        if (titre == null) {
            titre = "Inscript'ENSA";
        }

        HttpSession session = req.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("role") : null;
        String cne = (session != null) ? (String) session.getAttribute("cne") : null;

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"fr\">");
        out.println("<head>");
        out.println("  <meta charset=\"UTF-8\">");
        out.println("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("  <title>" + Page.echapper(titre) + " - Inscript'ENSA</title>");
        out.println("  <style>");
        out.println("    body { font-family: system-ui, -apple-system, sans-serif; margin: 0; background: #f1f5f9; color: #0f172a; }");
        out.println("    header { background: #0f294a; color: #fff; padding: 14px 28px; display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 16px; }");
        out.println("    header a { color: #e2e8f0; text-decoration: none; font-weight: 500; }");
        out.println("    header a:hover { color: #ffffff; text-decoration: underline; }");
        out.println("    .nav-left, .nav-right { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; }");
        out.println("    .brand { font-size: 1.2rem; font-weight: 700; color: #fff; }");
        out.println("    main { max-width: 960px; margin: 28px auto; background: #fff; padding: 28px 32px; border-radius: 10px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); }");
        out.println("    table { width: 100%; border-collapse: collapse; margin-top: 12px; }");
        out.println("    th, td { padding: 10px 12px; border-bottom: 1px solid #e2e8f0; text-align: left; }");
        out.println("    th { background: #f8fafc; font-weight: 600; }");
        out.println("    .btn { background: #1d4ed8; color: #fff; border: none; padding: 7px 14px; border-radius: 6px; cursor: pointer; font-weight: 500; }");
        out.println("    .btn:hover { background: #1e40af; }");
        out.println("    .btn-danger { background: #dc2626; color: #fff; border: none; padding: 6px 12px; border-radius: 6px; cursor: pointer; font-weight: 500; }");
        out.println("    .btn-danger:hover { background: #b91c1c; }");
        out.println("    .btn-logout { background: #334155; color: #fff; border: 1px solid #475569; padding: 6px 12px; border-radius: 6px; cursor: pointer; font-size: 0.9rem; }");
        out.println("    .btn-logout:hover { background: #475569; }");
        out.println("    .badge-ok { background: #dcfce7; color: #166534; padding: 3px 8px; border-radius: 999px; font-size: 0.85rem; }");
        out.println("    .badge-full { background: #fee2e2; color: #991b1b; padding: 3px 8px; border-radius: 999px; font-size: 0.85rem; }");
        out.println("    footer { max-width: 960px; margin: 16px auto 32px; color: #64748b; font-size: 0.85rem; padding: 0 12px; }");
        out.println("  </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<header>");
        out.println("  <div class=\"nav-left\">");
        out.println("    <a href=\"" + ctx + "/modules\" class=\"brand\">Inscript'ENSA</a>");
        out.println("    <a href=\"" + ctx + "/modules\">Catalogue</a>");
        out.println("    <form method=\"get\" action=\"" + ctx + "/recherche\" style=\"display:inline-flex; gap:6px; margin:0;\">");
        out.println("      <input type=\"text\" name=\"q\" placeholder=\"Code ou intitulé\" style=\"padding:5px 9px; border-radius:5px; border:none;\">");
        out.println("      <button type=\"submit\" class=\"btn\" style=\"padding:5px 10px;\">Rechercher</button>");
        out.println("    </form>");
        out.println("  </div>");
        out.println("  <div class=\"nav-right\">");

        if ("etudiant".equals(role) && cne != null) {
            out.println("    <a href=\"" + ctx + "/etudiant/dossier\">Mon dossier</a>");
            out.println("    <a href=\"" + ctx + "/etudiant/panier\">Mon panier</a>");
            out.println("    <form method=\"post\" action=\"" + ctx + "/deconnexion\" style=\"margin:0;\">");
            out.println("      <button type=\"submit\" class=\"btn-logout\">Déconnexion (" + Page.echapper(cne) + ")</button>");
            out.println("    </form>");
        } else if ("admin".equals(role)) {
            out.println("    <a href=\"" + ctx + "/admin/inscrits\">Administration</a>");
            out.println("    <a href=\"" + ctx + "/admin/modules/nouveau\">Nouveau module</a>");
            out.println("    <form method=\"post\" action=\"" + ctx + "/deconnexion\" style=\"margin:0;\">");
            out.println("      <button type=\"submit\" class=\"btn-logout\">Déconnexion (admin)</button>");
            out.println("    </form>");
        } else {
            out.println("    <a href=\"" + ctx + "/connexion\">Connexion</a>");
        }

        out.println("  </div>");
        out.println("</header>");
        out.println("<main>");
        out.println("  <h1>" + Page.echapper(titre) + "</h1>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}