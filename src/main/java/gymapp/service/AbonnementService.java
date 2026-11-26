package gymapp.service;

import gymapp.dao.AbonnementDAO;
import gymapp.model.Abonnement;
import gymapp.model.Adherent;
import gymapp.model.Formule;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AbonnementService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AbonnementDAO dao = new AbonnementDAO();

    public Abonnement inscrire(Adherent a, Formule f, LocalDate debut) {
        if (a == null || f == null || debut == null) {
            throw new IllegalArgumentException("Choisissez un adhérent, une formule et une date de début.");
        }
        Abonnement dernier = dao.findDernierParAdherent(a.getId());
        if (dernier != null && !dernier.getDateFin().isBefore(debut)) {
            throw new IllegalStateException("Cet adhérent est déjà abonné jusqu'au " + dernier.getDateFin().format(FORMAT)
                    + ".\nUtilisez « Renouveler ».");
        }
        return dao.create(new Abonnement(debut, f.calculerDateFin(debut), a, f));
    }

    /**
     * Règle R4 : crée un NOUVEL abonnement à la suite du dernier, l'ancien n'est pas modifié.
     * formule == null : on garde la formule du dernier abonnement.
     */
    public Abonnement renouveler(Adherent a, Formule formule) {
        if (a == null) {
            throw new IllegalArgumentException("Choisissez un adhérent.");
        }
        Abonnement dernier = dao.findDernierParAdherent(a.getId());
        if (dernier == null) {
            throw new IllegalStateException("Aucun abonnement pour cet adhérent : utilisez « Inscrire ».");
        }
        Formule f = formule != null ? formule : dernier.getFormule();
        LocalDate lendemain = dernier.getDateFin().plusDays(1);
        LocalDate debut = LocalDate.now().isAfter(lendemain) ? LocalDate.now() : lendemain;
        return dao.create(new Abonnement(debut, f.calculerDateFin(debut), a, f));
    }

    public List<Abonnement> lister() {
        return dao.findAll();
    }

    public List<Abonnement> getActifs() {
        return dao.findAll().stream().filter(Abonnement::estActif).toList();
    }

    public List<Abonnement> getExpires() {
        return dao.findAll().stream().filter(Abonnement::estExpire).toList();
    }

    public List<Abonnement> getExpirantBientot(int jours) {
        return dao.findAll().stream().filter(a -> a.estActif() && a.joursRestants() <= jours).toList();
    }

    /** Refusé par la base (RESTRICT) si des paiements existent : règle R6. */
    public void supprimer(Abonnement a) {
        dao.delete(a.getId());
    }
}
