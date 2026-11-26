package gymapp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Paiement {

    private int id;
    private LocalDate datePaiement;
    private BigDecimal montant;
    private Abonnement abonnement;

    public Paiement(LocalDate datePaiement, BigDecimal montant, Abonnement abonnement) {
        this(0, datePaiement, montant, abonnement);
    }

    public Paiement(int id, LocalDate datePaiement, BigDecimal montant, Abonnement abonnement) {
        this.id = id;
        this.datePaiement = datePaiement;
        this.montant = montant;
        this.abonnement = abonnement;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }
    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public Abonnement getAbonnement() { return abonnement; }
    public void setAbonnement(Abonnement abonnement) { this.abonnement = abonnement; }
}
