package gymapp.service;

import gymapp.dao.AdherentDAO;
import gymapp.model.Adherent;
import java.util.List;
import java.util.regex.Pattern;

public class AdherentService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final AdherentDAO dao = new AdherentDAO();

    public List<Adherent> lister() {
        return dao.findAll();
    }

    public List<Adherent> rechercher(String motCle) {
        return dao.rechercher(motCle.trim());
    }

    public Adherent ajouter(Adherent a) {
        valider(a);
        return dao.create(a);
    }

    public void modifier(Adherent a) {
        valider(a);
        dao.update(a);
    }

    /** Refusé par la base (RESTRICT) si l'adhérent a des abonnements : règle R6. */
    public void supprimer(Adherent a) {
        dao.delete(a.getId());
    }

    /** Partagé avec l'espace adhérent. Les champs vides deviennent null (l'e-mail est UNIQUE en base). */
    static void valider(Adherent a) {
        a.setNom(nettoyer(a.getNom()));
        a.setTelephone(nettoyer(a.getTelephone()));
        a.setEmail(nettoyer(a.getEmail()));
        if (a.getNom() == null) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (a.getEmail() != null && !EMAIL.matcher(a.getEmail()).matches()) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }
    }

    private static String nettoyer(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
