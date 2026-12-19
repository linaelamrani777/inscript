package ma.ensaf.inscript.dao;

import ma.ensaf.inscript.model.Module;

import java.util.List;

public interface ModuleDao {
    List<Module> listerTous();
    List<Module> listerParFiliere(String filiere);
    List<Module> rechercher(String motCle);
    Module trouverParCode(String code);
    void creer(Module module);
    boolean supprimer(String code);
    boolean prendrePlace(String code);
    void libererPlace(String code);
}