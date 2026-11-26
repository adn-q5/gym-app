package gymapp.model;

/** Statut calculé à partir des dates, jamais stocké en base (règle R3). */
public enum StatutAbonnement {
    A_VENIR("À venir"),
    ACTIF("Actif"),
    EXPIRE("Expiré");

    private final String libelle;

    StatutAbonnement(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
