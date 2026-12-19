package ma.ensaf.inscript.filtre;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class MaintenanceFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        Boolean maintenance = (Boolean) req.getServletContext().getAttribute("maintenance");
        String path = req.getServletPath();

        boolean autorise = "/connexion".equals(path)
                || "/deconnexion".equals(path)
                || (path != null && path.startsWith("/admin"));

        if (Boolean.TRUE.equals(maintenance) && !autorise) {
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Inscript'ENSA est en maintenance");
            return;
        }

        chain.doFilter(request, response);
    }
}