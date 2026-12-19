package ma.ensaf.inscript.dao;

import ma.ensaf.inscript.model.Module;

import java.util.List;

public class EssaiDao {
    public static void main(String[] args) {
        // Adapt the constructor arguments to match your ModuleDaoJdbc
        String url = "jdbc:mysql://localhost:3306/inscript_ensa?serverTimezone=UTC";
        String user = "root";
        String password = ""; // your MySQL password

        BaseDeDonnees bdd = new BaseDeDonnees(url, user, password);
        ModuleDao moduleDao = new ModuleDaoJdbc(bdd);
        // 1. Normal lookup
        System.out.println("Total modules: " + moduleDao.listerTous().size());

        // 2. SQL injection tests
        String payload = "' OR '1'='1";
        List<Module> resRecherche = moduleDao.rechercher(payload);
        Module resCode = moduleDao.trouverParCode(payload);

        System.out.println("rechercher(\"" + payload + "\") -> " + resRecherche.size() + " module(s)");
        System.out.println("trouverParCode(\"" + payload + "\") -> " + resCode);
    }
}