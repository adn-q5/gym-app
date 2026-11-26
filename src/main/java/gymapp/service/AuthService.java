package gymapp.service;

import gymapp.dao.UtilisateurDAO;
import gymapp.model.Adherent;
import gymapp.model.Role;
import gymapp.model.Utilisateur;
import gymapp.util.PasswordUtil;
import gymapp.util.Session;
import java.util.List;

/** Authentification et gestion des comptes utilisateurs. */
public class AuthService {

    private final UtilisateurDAO dao = new UtilisateurDAO();

    /** Renvoie l'utilisateur si login et mot de passe sont corrects, sinon null. */
    public Utilisateur authentifier(String login, String motDePasse) {
        Utilisateur u = dao.findByLogin(login);
        return u != null && u.getPassword().equals(PasswordUtil.hasher(motDePasse)) ? u : null;
    }

    public void changerMotDePasse(String ancien, String nouveau) {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            throw new IllegalStateException("Aucun utilisateur connecté.");
        }
        if (!u.getPassword().equals(PasswordUtil.hasher(ancien))) {
            throw new IllegalArgumentException("Mot de passe actuel incorrect.");
        }
        verifierMotDePasse(nouveau);
        String hash = PasswordUtil.hasher(nouveau);
        dao.updatePassword(u.getId(), hash);
        u.setPassword(hash);
    }

    public List<Utilisateur> lister() {
        return dao.findAll();
    }

    public Utilisateur creerGestionnaire(String login, String motDePasse) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }
        verifierMotDePasse(motDePasse);
        return dao.create(new Utilisateur(login.trim(), PasswordUtil.hasher(motDePasse), Role.GESTIONNAIRE, null));
    }

    /** Option A : login = e-mail, renvoie le mot de passe temporaire (affiché une seule fois). */
    public String creerCompteAdherent(Adherent a) {
        if (a.getEmail() == null || a.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'adhérent doit avoir un e-mail : il sert de login.");
        }
        String motDePasse = PasswordUtil.motDePasseTemporaire();
        dao.create(new Utilisateur(a.getEmail(), PasswordUtil.hasher(motDePasse), Role.ADHERENT, a));
        return motDePasse;
    }

    public void supprimer(Utilisateur u) {
        if (u.getId() == Session.getUtilisateur().getId()) {
            throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        dao.delete(u.getId());
    }

    private static void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
    }
}
