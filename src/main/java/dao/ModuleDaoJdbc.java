package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ma.ensaf.inscript.model.Module;

public class ModuleDaoJdbc implements ModuleDao {

    private final String url;
    private final String user;
    private final String password;

    public ModuleDaoJdbc(String url, String user, String password) {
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
    public List<Module> findAll() throws DaoException {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module ORDER BY code";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Module m = new Module(
                        rs.getString("code"),
                        rs.getString("intitule"),
                        rs.getString("filiere"),
                        rs.getInt("semestre"),
                        rs.getInt("places")
                );
                modules.add(m);
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des modules", e);
        }
        return modules;
    }

    @Override
    public List<Module> findByFiliere(String filiere) throws DaoException {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module WHERE filiere = ? ORDER BY code";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, filiere);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Module m = new Module(
                            rs.getString("code"),
                            rs.getString("intitule"),
                            rs.getString("filiere"),
                            rs.getInt("semestre"),
                            rs.getInt("places")
                    );
                    modules.add(m);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des modules par filière", e);
        }
        return modules;
    }

    @Override
    public Module findByCode(String code) throws DaoException {
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module WHERE code = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Module(
                            rs.getString("code"),
                            rs.getString("intitule"),
                            rs.getString("filiere"),
                            rs.getInt("semestre"),
                            rs.getInt("places")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du module " + code, e);
        }
    }

    @Override
    public boolean prendrePlace(String code) throws DaoException {
        String sql = "UPDATE module SET places = places - 1 WHERE code = ? AND places > 0";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'inscription au module " + code, e);
        }
    }

    @Override
    public List<Module> findByEtudiant(String cne) throws DaoException {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT m.code, m.intitule, m.filiere, m.semestre, m.places " +
                "FROM module m " +
                "JOIN inscription i ON m.code = i.code_module " +
                "WHERE i.cne = ? " +
                "ORDER BY m.semestre, m.code";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cne);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Module m = new Module(
                            rs.getString("code"),
                            rs.getString("intitule"),
                            rs.getString("filiere"),
                            rs.getInt("semestre"),
                            rs.getInt("places")
                    );
                    modules.add(m);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des modules de l'étudiant " + cne, e);
        }
        return modules;
    }

    @Override
    public boolean inscrireEtudiant(String cne, String codeModule) throws DaoException {
        String sqlUpdate = "UPDATE module SET places = places - 1 WHERE code = ? AND places > 0";
        String sqlInsert = "INSERT INTO inscription (cne, code_module) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
                 PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {

                psUpdate.setString(1, codeModule);
                if (psUpdate.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }

                psInsert.setString(1, cne);
                psInsert.setString(2, codeModule);
                psInsert.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                    return false;
                }
                throw new DaoException("Erreur lors de l'inscription au module " + codeModule, e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur de connexion JDBC lors de l'inscription", e);
        }
    }
}