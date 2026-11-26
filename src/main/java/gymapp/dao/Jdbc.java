package gymapp.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Code JDBC commun aux DAO : uniquement des PreparedStatement (pas d'injection SQL). */
final class Jdbc {

    /** Transforme la ligne courante d'un ResultSet en objet. */
    interface Mapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private Jdbc() {
    }

    static <T> List<T> liste(String sql, Mapper<T> mapper, Object... params) {
        try (PreparedStatement ps = preparer(sql, Statement.NO_GENERATED_KEYS, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> resultat = new ArrayList<>();
            while (rs.next()) {
                resultat.add(mapper.map(rs));
            }
            return resultat;
        } catch (SQLException e) {
            throw DAOException.de(e);
        }
    }

    /** Premier résultat, ou null si aucun. */
    static <T> T un(String sql, Mapper<T> mapper, Object... params) {
        List<T> resultat = liste(sql, mapper, params);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    static void executer(String sql, Object... params) {
        try (PreparedStatement ps = preparer(sql, Statement.NO_GENERATED_KEYS, params)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOException.de(e);
        }
    }

    /** INSERT qui renvoie l'id AUTO_INCREMENT généré. */
    static int inserer(String sql, Object... params) {
        try (PreparedStatement ps = preparer(sql, Statement.RETURN_GENERATED_KEYS, params)) {
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw DAOException.de(e);
        }
    }

    private static PreparedStatement preparer(String sql, int cles, Object... params) throws SQLException {
        PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql, cles);
        try {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps;
        } catch (SQLException e) {
            ps.close();
            throw e;
        }
    }
}
