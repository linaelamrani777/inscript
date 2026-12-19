package ma.ensaf.inscript.web;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.ensaf.inscript.dao.BaseDeDonnees;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.dao.ModuleDaoJdbc;
import ma.ensaf.inscript.model.Donnees;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

@WebListener
public class DemarrageListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();

        String url = ctx.getInitParameter("jdbc.url");
        if (url == null || url.isBlank()) {
            url = "jdbc:mysql://localhost:3306/inscript_ensa?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        }
        String user = ctx.getInitParameter("jdbc.utilisateur");
        if (user == null || user.isBlank()) {
            user = "inscript";
        }
        String pass = ctx.getInitParameter("jdbc.motDePasse");
        if (pass == null) {
            pass = "inscript2026";
        }

        System.out.println(">>> JDBC URL = " + url + " | user = " + user);

        try {
            BaseDeDonnees bdd = new BaseDeDonnees(url, user, pass);
            ModuleDao moduleDao = new ModuleDaoJdbc(bdd);
            Donnees donnees = new Donnees(moduleDao);

            String delaiParam = ctx.getInitParameter("delaiVerificationMs");
            if (delaiParam != null && !delaiParam.isBlank()) {
                try {
                    donnees.setDelaiVerificationMs(Long.parseLong(delaiParam.trim()));
                } catch (NumberFormatException ignored) {
                }
            }

            ctx.setAttribute("moduleDao", moduleDao);
            ctx.setAttribute("donnees", donnees);
            System.out.println(">>> Inscript'ENSA demarree (MySQL): " + moduleDao.listerTous().size()
                    + " modules (delai=" + donnees.getDelaiVerificationMs() + " ms)");
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Donnees donnees = (Donnees) sce.getServletContext().getAttribute("donnees");
        int total = (donnees != null) ? donnees.nombreInscriptions() : 0;
        System.out.println(">>> Inscript'ENSA arretee: " + total + " inscription(s) enregistree(s)");

        AbandonedConnectionCleanupThread.checkedShutdown();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver d = drivers.nextElement();
            if (d.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(d);
                } catch (SQLException ignored) {
                }
            }
        }
    }
}