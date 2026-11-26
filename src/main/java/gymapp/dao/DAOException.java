package gymapp.dao;

import java.sql.SQLException;

/** Erreur d'accès aux données, avec un message lisible pour l'interface. */
public class DAOException extends RuntimeException {

    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }

    static DAOException de(SQLException e) {
        return switch (e.getErrorCode()) {
            case 1062 -> new DAOException("Cette valeur existe déjà (login, e-mail ou désignation en double).", e);
            case 1451 -> new DAOException("Suppression impossible : des données liées existent (abonnements ou paiements).", e);
            case 3819 -> new DAOException("Valeur refusée par la base (contrainte CHECK).", e);
            default -> new DAOException("Erreur de base de données : " + e.getMessage(), e);
        };
    }
}
