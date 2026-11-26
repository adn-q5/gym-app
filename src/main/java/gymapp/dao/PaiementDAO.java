package gymapp.dao;

import gymapp.model.Paiement;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaiementDAO implements CrudDAO<Paiement> {

    private static final String SELECT = "SELECT p.id AS p_id, p.date_paiement, p.montant, " + AbonnementDAO.COLONNES
            + " FROM paiement p JOIN abonnement ab ON ab.id = p.abonnement_id" + AbonnementDAO.JOINTURES;

    private static Paiement map(ResultSet rs) throws SQLException {
        return new Paiement(rs.getInt("p_id"), rs.getObject("date_paiement", LocalDate.class),
                rs.getBigDecimal("montant"), AbonnementDAO.map(rs));
    }

    @Override
    public Paiement create(Paiement p) {
        p.setId(Jdbc.inserer("INSERT INTO paiement (date_paiement, montant, abonnement_id) VALUES (?, ?, ?)",
                p.getDatePaiement(), p.getMontant(), p.getAbonnement().getId()));
        return p;
    }

    @Override
    public Paiement findById(int id) {
        return Jdbc.un(SELECT + " WHERE p.id = ?", PaiementDAO::map, id);
    }

    @Override
    public List<Paiement> findAll() {
        return Jdbc.liste(SELECT + " ORDER BY p.date_paiement DESC, p.id DESC", PaiementDAO::map);
    }

    @Override
    public void update(Paiement p) {
        Jdbc.executer("UPDATE paiement SET date_paiement = ?, montant = ?, abonnement_id = ? WHERE id = ?",
                p.getDatePaiement(), p.getMontant(), p.getAbonnement().getId(), p.getId());
    }

    @Override
    public void delete(int id) {
        Jdbc.executer("DELETE FROM paiement WHERE id = ?", id);
    }

    public List<Paiement> findByAdherent(int adherentId) {
        return Jdbc.liste(SELECT + " WHERE ab.adherent_id = ? ORDER BY p.date_paiement DESC, p.id DESC",
                PaiementDAO::map, adherentId);
    }

    public BigDecimal totalPaye(int abonnementId) {
        return Jdbc.un("SELECT COALESCE(SUM(montant), 0) FROM paiement WHERE abonnement_id = ?",
                rs -> rs.getBigDecimal(1), abonnementId);
    }

    /** Total payé par abonnement (une seule requête pour remplir un tableau). */
    public Map<Integer, BigDecimal> totauxParAbonnement() {
        Map<Integer, BigDecimal> totaux = new HashMap<>();
        Jdbc.liste("SELECT abonnement_id, SUM(montant) FROM paiement GROUP BY abonnement_id",
                rs -> totaux.put(rs.getInt(1), rs.getBigDecimal(2)));
        return totaux;
    }
}
