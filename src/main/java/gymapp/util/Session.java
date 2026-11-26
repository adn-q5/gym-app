package gymapp.util;

import gymapp.model.Role;
import gymapp.model.Utilisateur;

/** Mémorise l'utilisateur connecté pendant toute l'exécution. */
public final class Session {

    private static Utilisateur utilisateur;

    private Session() {
    }

    public static void ouvrir(Utilisateur u) {
        utilisateur = u;
    }

    public static void fermer() {
        utilisateur = null;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public static Role getRole() {
        return utilisateur == null ? null : utilisateur.getRole();
    }

    /** 0 si personne n'est connecté ou si ce n'est pas un compte adhérent. */
    public static int getAdherentId() {
        return utilisateur == null || utilisateur.getAdherent() == null ? 0 : utilisateur.getAdherent().getId();
    }
}
