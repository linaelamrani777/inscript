package ma.ensaf.inscript.dao;

import ma.ensaf.inscript.model.Module;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ModuleDaoJdbc implements ModuleDao {

    private final BaseDeDonnees bdd;

    public ModuleDaoJdbc(BaseDeDonnees bdd) {
        this.bdd = bdd;
    }

    @Override
    public List<Module> listerTous() {
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module ORDER BY code";
        List<Module> liste = new ArrayList<>();
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(hydrater(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du listage des modules", e);
        }
        return liste;
    }

    @Override
    public List<Module> listerParFiliere(String filiere) {
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module WHERE filiere = ? ORDER BY code";
        List<Module> liste = new ArrayList<>();
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, filiere);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(hydrater(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du filtrage par filière", e);
        }
        return liste;
    }

    @Override
    public List<Module> rechercher(String motCle) {
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module "
                + "WHERE LOWER(code) LIKE ? OR LOWER(intitule) LIKE ? ORDER BY code";
        String motif = "%" + motCle.toLowerCase() + "%";
        List<Module> liste = new ArrayList<>();
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(hydrater(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche de modules", e);
        }
        return liste;
    }

    @Override
    public Module trouverParCode(String code) {
        String sql = "SELECT code, intitule, filiere, semestre, places FROM module WHERE code = ?";
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return hydrater(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du module " + code, e);
        }
        return null;
    }

    @Override
    public void creer(Module m) {
        String sql = "INSERT INTO module (code, intitule, filiere, semestre, places) VALUES (?, ?, ?, ?, ?)";
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, m.getCode());
            ps.setString(2, m.getIntitule());
            ps.setString(3, m.getFiliere());
            ps.setInt(4, m.getSemestre());
            ps.setInt(5, m.getPlaces());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du module " + m.getCode(), e);
        }
    }

    @Override
    public boolean supprimer(String code) {
        String sql = "DELETE FROM module WHERE code = ?";
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du module " + code, e);
        }
    }

    @Override
    public boolean prendrePlace(String code) {
        String sql = "UPDATE module SET places = places - 1 WHERE code = ? AND places > 0";
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la réservation d'une place pour " + code, e);
        }
    }

    @Override
    public void libererPlace(String code) {
        String sql = "UPDATE module SET places = places + 1 WHERE code = ?";
        try (Connection cnx = bdd.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la libération d'une place pour " + code, e);
        }
    }

    private Module hydrater(ResultSet rs) throws SQLException {
        return new Module(
                rs.getString("code"),
                rs.getString("intitule"),
                rs.getString("filiere"),
                rs.getInt("semestre"),
                rs.getInt("places")
        );
    }
}