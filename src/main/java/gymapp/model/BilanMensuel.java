package gymapp.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Résultat transitoire du bilan, jamais enregistré. */
public record BilanMensuel(YearMonth mois, int inscriptions, int actifs, BigDecimal chiffreAffaires) {
}
