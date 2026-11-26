package gymapp.ui;

import gymapp.util.Session;
import java.awt.Component;
import java.awt.Window;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Petites fonctions communes aux écrans (messages, dates, montants, tableaux). */
final class Ui {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private Ui() {
    }

    /** Modèle de JTable en lecture seule. */
    static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    /** Vide le tableau et renvoie son modèle, prêt pour addRow(). */
    static DefaultTableModel vider(JTable table) {
        DefaultTableModel modele = (DefaultTableModel) table.getModel();
        modele.setRowCount(0);
        return modele;
    }

    static String date(LocalDate d) {
        return d == null ? "" : d.format(DATE);
    }

    static LocalDate lireDate(String texte) {
        try {
            return LocalDate.parse(texte.trim(), DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide « " + texte.trim() + " » : format attendu jj/mm/aaaa.");
        }
    }

    static BigDecimal lireMontant(String texte) {
        try {
            return new BigDecimal(texte.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Montant invalide « " + texte.trim() + " ».");
        }
    }

    static int lireEntier(String texte, String champ) {
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(champ + " : nombre entier attendu.");
        }
    }

    static String dh(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString() + " DH";
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    static void erreur(Component parent, RuntimeException e) {
        erreur(parent, e.getMessage() != null ? e.getMessage() : e.toString());
    }

    static boolean confirmer(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Ferme toutes les fenêtres de la session et revient à l'écran de connexion. */
    static void deconnecter() {
        Session.fermer();
        for (Window w : Window.getWindows()) {
            w.dispose();
        }
        new LoginFrame().setVisible(true);
    }
}
