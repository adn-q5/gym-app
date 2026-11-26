package gymapp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Formule {

    private int id;
    private String designation;
    private int duree;          // en mois
    private BigDecimal tarif;

    public Formule() {
    }

    public Formule(String designation, int duree, BigDecimal tarif) {
        this(0, designation, duree, tarif);
    }

    public Formule(int id, String designation, int duree, BigDecimal tarif) {
        this.id = id;
        this.designation = designation;
        this.duree = duree;
        this.tarif = tarif;
    }

    /** Règle R2 : dateFin = dateDébut + durée (mois) - 1 jour. */
    public LocalDate calculerDateFin(LocalDate debut) {
        return debut.plusMonths(duree).minusDays(1);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }
    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }

    @Override
    public String toString() {
        return designation + " (" + duree + " mois, " + tarif + " DH)";
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Formule f && id != 0 && id == f.id);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
