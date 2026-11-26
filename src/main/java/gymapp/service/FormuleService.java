package gymapp.service;

import gymapp.dao.FormuleDAO;
import gymapp.model.Formule;
import java.util.List;

public class FormuleService {

    private final FormuleDAO dao = new FormuleDAO();

    public List<Formule> lister() {
        return dao.findAll();
    }

    public Formule ajouter(Formule f) {
        valider(f);
        return dao.create(f);
    }

    /** Les abonnements existants gardent leur date de fin (stockée), même si la durée change. */
    public void modifier(Formule f) {
        valider(f);
        dao.update(f);
    }

    public void supprimer(Formule f) {
        dao.delete(f.getId());
    }

    private static void valider(Formule f) {
        if (f.getDesignation() == null || f.getDesignation().isBlank()) {
            throw new IllegalArgumentException("La désignation est obligatoire.");
        }
        f.setDesignation(f.getDesignation().trim());
        if (f.getDuree() <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive.");
        }
        if (f.getTarif() == null || f.getTarif().signum() <= 0) {
            throw new IllegalArgumentException("Le tarif doit être strictement positif.");
        }
    }
}
