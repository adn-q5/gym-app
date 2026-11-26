package gymapp.dao;

import gymapp.model.Abonnement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AbonnementDAO implements CrudDAO<Abonnement> {

    /** Colonnes et jointures partagées avec PaiementDAO : l'objet garde ses références Adherent et Formule. */
    static final String COLONNES = "ab.id AS ab_id, ab.date_debut, ab.date_fin, "
            + "ad.id AS ad_id, ad.nom, ad.telephone, ad.email, f.id AS f_id, f.designation, f.duree, f.tarif";
    static final String JOINTURES = " JOIN adherent ad ON ad.id = ab.adherent_id JOIN formule f ON f.id = ab.formule_id";
    private static final String SELECT = "SELECT " + COLONNES + " FROM abonnement ab" + JOINTURES;

    static Abonnement map(ResultSet rs) throws SQLException {
        return new Abonnement(rs.getInt("ab_id"),
                rs.getObject("date_debut", LocalDate.class),
                rs.getObject("date_fin", LocalDate.class),
                AdherentDAO.map(rs), FormuleDAO.map(rs));
    }

    @Override
    public Abonnement create(Abonnement a) {
        a.setId(Jdbc.inserer("INSERT INTO abonnement (date_debut, date_fin, adherent_id, formule_id) VALUES (?, ?, ?, ?)",
                a.getDateDebut(), a.getDateFin(), a.getAdherent().getId(), a.getFormule().getId()));
        return a;
    }

    @Override
    public Abonnement findById(int id) {
        return Jdbc.un(SELECT + " WHERE ab.id = ?", AbonnementDAO::map, id);
    }

    @Override
    public List<Abonnement> findAll() {
        return Jdbc.liste(SELECT + " ORDER BY ab.date_debut DESC, ab.id DESC", AbonnementDAO::map);
    }

    @Override
    public void update(Abonnement a) {
        Jdbc.executer("UPDATE abonnement SET date_debut = ?, date_fin = ?, adherent_id = ?, formule_id = ? WHERE id = ?",
                a.getDateDebut(), a.getDateFin(), a.getAdherent().getId(), a.getFormule().getId(), a.getId());
    }

    @Override
    public void delete(int id) {
        Jdbc.executer("DELETE FROM abonnement WHERE id = ?", id);
    }

    public List<Abonnement> findByAdherent(int adherentId) {
        return Jdbc.liste(SELECT + " WHERE ab.adherent_id = ? ORDER BY ab.date_debut DESC", AbonnementDAO::map, adherentId);
    }

    public Abonnement findDernierParAdherent(int adherentId) {
        return Jdbc.un(SELECT + " WHERE ab.adherent_id = ? ORDER BY ab.date_fin DESC LIMIT 1", AbonnementDAO::map, adherentId);
    }
}
