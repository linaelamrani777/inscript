package dao;

import ma.ensaf.inscript.model.Etudiant;

public interface EtudiantDao {
    Etudiant authentifier(String cne, String motDePasse) throws DaoException;
    Etudiant findByCne(String cne) throws DaoException;
}