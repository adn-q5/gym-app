package gymapp.dao;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Requêtes du bilan mensuel sur la période [d1, d2[. */
public class BilanDAO {

    /** Inscription = premier abonnement d'un adhérent (les renouvellements ne comptent pas). */
    public int compterInscriptions(LocalDate d1, LocalDate d2) {
        return Jdbc.un("SELECT COUNT(*) FROM (SELECT MIN(date_debut) AS premier FROM abonnement GROUP BY adherent_id) t "
                + "WHERE premier >= ? AND premier < ?", rs -> rs.getInt(1), d1, d2);
    }

    /** Abonnements actifs au moins un jour pendant la période. */
    public int compterActifs(LocalDate d1, LocalDate d2) {
        return Jdbc.un("SELECT COUNT(*) FROM abonnement WHERE date_debut < ? AND date_fin >= ?",
                rs -> rs.getInt(1), d2, d1);
    }

    public BigDecimal chiffreAffaires(LocalDate d1, LocalDate d2) {
        return Jdbc.un("SELECT COALESCE(SUM(montant), 0) FROM paiement WHERE date_paiement >= ? AND date_paiement < ?",
                rs -> rs.getBigDecimal(1), d1, d2);
    }
}
