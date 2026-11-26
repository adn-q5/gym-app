package gymapp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import gymapp.util.PasswordUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Règles métier testables sans base de données (clic droit sur le projet > Test). */
class ReglesMetierTest {

    private static final Formule MENSUEL = new Formule(1, "Mensuel", 1, new BigDecimal("300.00"));
    private static final Formule ANNUEL = new Formule(3, "Annuel", 12, new BigDecimal("2800.00"));

    private static Abonnement abo(LocalDate debut, LocalDate fin) {
        return new Abonnement(debut, fin, new Adherent(1, "Test", null, null), MENSUEL);
    }

    @Test
    void dateFinEgaleDebutPlusDureeMoinsUnJour() {   // R2
        assertEquals(LocalDate.of(2026, 1, 31), MENSUEL.calculerDateFin(LocalDate.of(2026, 1, 1)));
        assertEquals(LocalDate.of(2026, 3, 14), MENSUEL.calculerDateFin(LocalDate.of(2026, 2, 15)));
        assertEquals(LocalDate.of(2027, 3, 14), ANNUEL.calculerDateFin(LocalDate.of(2026, 3, 15)));
    }

    @Test
    void statutCalculeDepuisLesDates() {             // R3
        LocalDate auj = LocalDate.now();
        assertEquals(StatutAbonnement.A_VENIR, abo(auj.plusDays(1), auj.plusDays(30)).getStatut());
        assertEquals(StatutAbonnement.ACTIF, abo(auj.minusDays(5), auj).getStatut());
        assertEquals(StatutAbonnement.EXPIRE, abo(auj.minusDays(30), auj.minusDays(1)).getStatut());
        assertEquals(1, abo(auj.minusDays(5), auj).joursRestants());
        assertEquals(0, abo(auj.minusDays(30), auj.minusDays(1)).joursRestants());
        assertEquals(30, abo(auj.plusDays(1), auj.plusDays(30)).joursRestants());
    }

    @Test
    void invariantRoleAdherent() {
        Adherent a = new Adherent(1, "Test", null, "t@mail.ma");
        assertThrows(IllegalArgumentException.class, () -> new Utilisateur("x", "h", Role.ADHERENT, null));
        assertThrows(IllegalArgumentException.class, () -> new Utilisateur("x", "h", Role.GESTIONNAIRE, a));
        assertEquals(a, new Utilisateur("x", "h", Role.ADHERENT, a).getAdherent());
    }

    @Test
    void hashIdentiqueAuSha2DeMySQL() {              // R7 : SHA2('admin123', 256)
        assertEquals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9", PasswordUtil.hasher("admin123"));
    }
}
