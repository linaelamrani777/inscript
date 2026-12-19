package ma.ensaf.inscript.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;

import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class PresenceListener implements ServletContextListener, HttpSessionAttributeListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute("connectes", new AtomicInteger(0));
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if ("cne".equals(event.getName())) {
            AtomicInteger compteur = (AtomicInteger) event.getSession().getServletContext().getAttribute("connectes");
            if (compteur != null) {
                compteur.incrementAndGet();
            }
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if ("cne".equals(event.getName())) {
            AtomicInteger compteur = (AtomicInteger) event.getSession().getServletContext().getAttribute("connectes");
            if (compteur != null) {
                compteur.decrementAndGet();
            }
        }
    }
}