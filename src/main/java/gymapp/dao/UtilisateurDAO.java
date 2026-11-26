package gymapp.dao;

import gymapp.model.Adherent;
import gymapp.model.Role;
import gymapp.model.Utilisateur;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UtilisateurDAO implements CrudDAO<Utilisateur> {

    private static final String SELECT = "SELECT u.id, u.login, u.password, u.role, "
            + "ad.id AS ad_id, ad.nom, ad.telephone, ad.email "
            + "FROM utilisateur u LEFT JOIN adherent ad ON ad.id = u.adherent_id";

    private static Utilisateur map(ResultSet rs) throws SQLException {
        Adherent adherent = rs.getObject("ad_id") == null ? null : AdherentDAO.map(rs);
        return new Utilisateur(rs.getInt("id"), rs.getString("login"), rs.getString("password"),
                Role.valueOf(rs.getString("role")), adherent);
    }

    private static Integer adherentId(Utilisateur u) {
        return u.getAdherent() == null ? null : u.getAdherent().getId();
    }

    @Override
    public Utilisateur create(Utilisateur u) {
        u.setId(Jdbc.inserer("INSERT INTO utilisateur (login, password, role, adherent_id) VALUES (?, ?, ?, ?)",
                u.getLogin(), u.getPassword(), u.getRole().name(), adherentId(u)));
        return u;
    }

    @Override
    public Utilisateur findById(int id) {
        return Jdbc.un(SELECT + " WHERE u.id = ?", UtilisateurDAO::map, id);
    }

    @Override
    public List<Utilisateur> findAll() {
        return Jdbc.liste(SELECT + " ORDER BY u.role, u.login", UtilisateurDAO::map);
    }

    @Override
    public void update(Utilisateur u) {
        Jdbc.executer("UPDATE utilisateur SET login = ?, password = ?, role = ?, adherent_id = ? WHERE id = ?",
                u.getLogin(), u.getPassword(), u.getRole().name(), adherentId(u), u.getId());
    }

    @Override
    public void delete(int id) {
        Jdbc.executer("DELETE FROM utilisateur WHERE id = ?", id);
    }

    public Utilisateur findByLogin(String login) {
        return Jdbc.un(SELECT + " WHERE u.login = ?", UtilisateurDAO::map, login);
    }

    public void updatePassword(int id, String hash) {
        Jdbc.executer("UPDATE utilisateur SET password = ? WHERE id = ?", hash, id);
    }
}
