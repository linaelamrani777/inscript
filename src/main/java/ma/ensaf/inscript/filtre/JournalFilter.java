package ma.ensaf.inscript.filtre;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class JournalFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String methode = req.getMethod();
        String uri = req.getRequestURI();
        System.out.println("--> " + methode + " " + uri);

        long debut = System.currentTimeMillis();
        chain.doFilter(request, response);
        long duree = System.currentTimeMillis() - debut;

        System.out.println("<-- " + resp.getStatus() + " " + uri + " en " + duree + " ms");
    }
}