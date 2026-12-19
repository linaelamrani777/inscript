package dao;

import ma.ensaf.inscript.model.Etudiant;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EtudiantDaoJdbc implements EtudiantDao {

    private final String url;
    private final String user;
    private final String password;

    public EtudiantDaoJdbc(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL introuvable dans le classpath", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Etudiant authentifier(String cne, String motDePasse) throws DaoException {
        String sql = "SELECT cne, nom, prenom, filiere, mot_de_passe FROM etudiant WHERE cne = ? AND mot_de_passe = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cne);
            ps.setString(2, motDePasse);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Etudiant(
                            rs.getString("cne"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("filiere"),
                            rs.getString("mot_de_passe")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'authentification de l'étudiant", e);
        }
    }

    @Override
    public Etudiant findByCne(String cne) throws DaoException {
        String sql = "SELECT cne, nom, prenom, filiere, mot_de_passe FROM etudiant WHERE cne = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cne);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Etudiant(
                            rs.getString("cne"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("filiere"),
                            rs.getString("mot_de_passe")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'étudiant " + cne, e);
        }
    }
}