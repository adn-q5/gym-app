package gymapp.dao;

import gymapp.model.Formule;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FormuleDAO implements CrudDAO<Formule> {

    private static final String SELECT = "SELECT id AS f_id, designation, duree, tarif FROM formule";

    /** Réutilisé par les DAO qui joignent la table formule (alias f_id). */
    static Formule map(ResultSet rs) throws SQLException {
        return new Formule(rs.getInt("f_id"), rs.getString("designation"), rs.getInt("duree"), rs.getBigDecimal("tarif"));
    }

    @Override
    public Formule create(Formule f) {
        f.setId(Jdbc.inserer("INSERT INTO formule (designation, duree, tarif) VALUES (?, ?, ?)",
                f.getDesignation(), f.getDuree(), f.getTarif()));
        return f;
    }

    @Override
    public Formule findById(int id) {
        return Jdbc.un(SELECT + " WHERE id = ?", FormuleDAO::map, id);
    }

    @Override
    public List<Formule> findAll() {
        return Jdbc.liste(SELECT + " ORDER BY duree", FormuleDAO::map);
    }

    @Override
    public void update(Formule f) {
        Jdbc.executer("UPDATE formule SET designation = ?, duree = ?, tarif = ? WHERE id = ?",
                f.getDesignation(), f.getDuree(), f.getTarif(), f.getId());
    }

    @Override
    public void delete(int id) {
        Jdbc.executer("DELETE FROM formule WHERE id = ?", id);
    }
}
