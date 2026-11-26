package gymapp.service;

import gymapp.dao.AbonnementDAO;
import gymapp.dao.AdherentDAO;
import gymapp.dao.PaiementDAO;
import gymapp.model.Abonnement;
import gymapp.model.Adherent;
import gymapp.model.Paiement;
import gymapp.model.Role;
import gymapp.util.Session;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Données de l'adhérent connecté. Sécurité : l'id de l'adhérent est toujours lu
 * dans la Session, jamais reçu de l'interface.
 */
public class EspaceAdherentService {

    private final AdherentDAO adherentDAO = new AdherentDAO();
    private final AbonnementDAO abonnementDAO = new AbonnementDAO();
    private final PaiementDAO paiementDAO = new PaiementDAO();

    private static int monId() {
        if (Session.getRole() != Role.ADHERENT) {
            throw new IllegalStateException("Accès réservé aux adhérents.");
        }
        return Session.getAdherentId();
    }

    public Adherent getMonProfil() {
        return adherentDAO.findById(monId());
    }

    /** Téléphone et e-mail seulement, pas le nom. */
    public void modifierCoordonnees(String telephone, String email) {
        Adherent a = getMonProfil();
        a.setTelephone(telephone);
        a.setEmail(email);
        AdherentService.valider(a);
        adherentDAO.update(a);
    }

    public List<Abonnement> getMesAbonnements() {
        return abonnementDAO.findByAdherent(monId());
    }

    public Abonnement getMonAbonnementCourant() {
        return getMesAbonnements().stream().filter(Abonnement::estActif).findFirst().orElse(null);
    }

    public List<Paiement> getMesPaiements() {
        return paiementDAO.findByAdherent(monId());
    }

    /** Somme des restes à payer de tous mes abonnements. */
    public BigDecimal getResteAPayer() {
        Map<Integer, BigDecimal> payes = new HashMap<>();
        for (Paiement p : getMesPaiements()) {
            payes.merge(p.getAbonnement().getId(), p.getMontant(), BigDecimal::add);
        }
        BigDecimal reste = BigDecimal.ZERO;
        for (Abonnement a : getMesAbonnements()) {
            reste = reste.add(PaiementService.resteAPayer(a, payes.getOrDefault(a.getId(), BigDecimal.ZERO)));
        }
        return reste;
    }
}
