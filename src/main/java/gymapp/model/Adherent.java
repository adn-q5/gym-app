package gymapp.model;

public class Adherent {

    private int id;
    private String nom;
    private String telephone;
    private String email;

    public Adherent() {
    }

    /** Création depuis un formulaire : MySQL génère l'id. */
    public Adherent(String nom, String telephone, String email) {
        this(0, nom, telephone, email);
    }

    /** Reconstruction par le DAO d'un adhérent lu en base. */
    public Adherent(int id, String nom, String telephone, String email) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.email = email;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /** Affichage dans un JComboBox&lt;Adherent&gt;. */
    @Override
    public String toString() {
        return nom;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Adherent a && id != 0 && id == a.id);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
