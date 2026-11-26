package gymapp.service;

import gymapp.dao.PaiementDAO;
import gymapp.model.Abonnement;
import gymapp.model.Paiement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PaiementService {

    private final PaiementDAO dao = new PaiementDAO();

    /** Règle R5 : paiement partiel possible, mais jamais plus que le reste à payer. */
    public Paiement enregistrer(Abonnement abo, BigDecimal montant, LocalDate date) {
        if (abo == null) {
            throw new IllegalArgumentException("Choisissez un abonnement.");
        }
        if (montant == null || montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif.");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date est obligatoire.");
        }
        BigDecimal reste = resteAPayer(abo);
        if (montant.compareTo(reste) > 0) {
            throw new IllegalArgumentException("Le montant dépasse le reste à payer (" + reste + " DH).");
        }
        return dao.create(new Paiement(date, montant, abo));
    }

    public BigDecimal resteAPayer(Abonnement abo) {
        return resteAPayer(abo, dao.totalPaye(abo.getId()));
    }

    /** Tarif de la formule moins ce qui est déjà payé, jamais négatif. */
    public static BigDecimal resteAPayer(Abonnement abo, BigDecimal dejaPaye) {
        return abo.getFormule().getTarif().subtract(dejaPaye).max(BigDecimal.ZERO);
    }

    public List<Paiement> lister() {
        return dao.findAll();
    }

    public Map<Integer, BigDecimal> totauxPayes() {
        return dao.totauxParAbonnement();
    }
}
