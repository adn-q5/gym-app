package gymapp.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Abonnement {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Adherent adherent;
    private Formule formule;

    public Abonnement(LocalDate dateDebut, LocalDate dateFin, Adherent adherent, Formule formule) {
        this(0, dateDebut, dateFin, adherent, formule);
    }

    public Abonnement(int id, LocalDate dateDebut, LocalDate dateFin, Adherent adherent, Formule formule) {
        this.id = id;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.adherent = adherent;
        this.formule = formule;
    }

    /** Attribut dérivé /statut : calculé, jamais stocké (règle R3). */
    public StatutAbonnement getStatut() {
        LocalDate aujourdhui = LocalDate.now();
        if (aujourdhui.isBefore(dateDebut)) {
            return StatutAbonnement.A_VENIR;
        }
        return aujourdhui.isAfter(dateFin) ? StatutAbonnement.EXPIRE : StatutAbonnement.ACTIF;
    }

    public boolean estActif() {
        return getStatut() == StatutAbonnement.ACTIF;
    }

    public boolean estExpire() {
        return getStatut() == StatutAbonnement.EXPIRE;
    }

    /** Jours restants, aujourd'hui compris (durée totale si l'abonnement n'a pas commencé). */
    public long joursRestants() {
        return switch (getStatut()) {
            case EXPIRE -> 0;
            case ACTIF -> ChronoUnit.DAYS.between(LocalDate.now(), dateFin) + 1;
            case A_VENIR -> ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
        };
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }
    public Formule getFormule() { return formule; }
    public void setFormule(Formule formule) { this.formule = formule; }

    @Override
    public String toString() {
        return "N° " + id + " - " + adherent.getNom() + " - " + formule.getDesignation()
                + " (" + dateDebut.format(FORMAT) + " au " + dateFin.format(FORMAT) + ")";
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Abonnement a && id != 0 && id == a.id);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
