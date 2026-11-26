package gymapp.model;

public class Utilisateur {

    private int id;
    private String login;
    private String password;    // hash SHA-256, jamais le mot de passe en clair
    private final Role role;
    private final Adherent adherent;

    public Utilisateur(String login, String password, Role role, Adherent adherent) {
        this(0, login, password, role, adherent);
    }

    public Utilisateur(int id, String login, String password, Role role, Adherent adherent) {
        // Invariant : role = ADHERENT <=> adherent != null
        if (role == null || (role == Role.ADHERENT) != (adherent != null)) {
            throw new IllegalArgumentException("Un compte ADHERENT doit être lié à un adhérent, un compte GESTIONNAIRE à aucun.");
        }
        this.id = id;
        this.login = login;
        this.password = password;
        this.role = role;
        this.adherent = adherent;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public Adherent getAdherent() { return adherent; }
}
