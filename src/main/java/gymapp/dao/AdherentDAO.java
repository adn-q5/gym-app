package gymapp.dao;

import gymapp.model.Adherent;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AdherentDAO implements CrudDAO<Adherent> {

    private static final String SELECT = "SELECT id AS ad_id, nom, telephone, email FROM adherent";

    /** Réutilisé par les DAO qui joignent la table adherent (alias ad_id). */
    static Adherent map(ResultSet rs) throws SQLException {
        return new Adherent(rs.getInt("ad_id"), rs.getString("nom"), rs.getString("telephone"), rs.getString("email"));
    }

    @Override
    public Adherent create(Adherent a) {
        a.setId(Jdbc.inserer("INSERT INTO adherent (nom, telephone, email) VALUES (?, ?, ?)",
                a.getNom(), a.getTelephone(), a.getEmail()));
        return a;
    }

    @Override
    public Adherent findById(int id) {
        return Jdbc.un(SELECT + " WHERE id = ?", AdherentDAO::map, id);
    }

    @Override
    public List<Adherent> findAll() {
        return Jdbc.liste(SELECT + " ORDER BY nom", AdherentDAO::map);
    }

    @Override
    public void update(Adherent a) {
        Jdbc.executer("UPDATE adherent SET nom = ?, telephone = ?, email = ? WHERE id = ?",
                a.getNom(), a.getTelephone(), a.getEmail(), a.getId());
    }

    @Override
    public void delete(int id) {
        Jdbc.executer("DELETE FROM adherent WHERE id = ?", id);
    }

    public List<Adherent> rechercher(String motCle) {
        String m = "%" + motCle + "%";
        return Jdbc.liste(SELECT + " WHERE nom LIKE ? OR telephone LIKE ? OR email LIKE ? ORDER BY nom",
                AdherentDAO::map, m, m, m);
    }
}
