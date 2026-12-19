package dao;

import java.util.List;
import ma.ensaf.inscript.model.Module;

public interface ModuleDao {
    List<Module> findAll() throws DaoException;
    List<Module> findByFiliere(String filiere) throws DaoException;
    Module findByCode(String code) throws DaoException;
    boolean prendrePlace(String code) throws DaoException;

    // Nouvelles méthodes pour le suivi des inscriptions par étudiant
    List<Module> findByEtudiant(String cne) throws DaoException;
    boolean inscrireEtudiant(String cne, String codeModule) throws DaoException;
}