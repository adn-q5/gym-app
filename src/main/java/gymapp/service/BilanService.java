package gymapp.service;

import gymapp.dao.BilanDAO;
import gymapp.model.BilanMensuel;
import java.time.LocalDate;
import java.time.YearMonth;

public class BilanService {

    private final BilanDAO dao = new BilanDAO();

    /** Lecture seule ; un mois sans données donne des zéros, pas une erreur. */
    public BilanMensuel generer(YearMonth mois) {
        LocalDate d1 = mois.atDay(1);
        LocalDate d2 = mois.plusMonths(1).atDay(1);
        return new BilanMensuel(mois, dao.compterInscriptions(d1, d2), dao.compterActifs(d1, d2), dao.chiffreAffaires(d1, d2));
    }
}
