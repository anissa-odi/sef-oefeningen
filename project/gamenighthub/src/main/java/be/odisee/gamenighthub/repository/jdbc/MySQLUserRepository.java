package be.odisee.gamenighthub.repository.jdbc;

import be.odisee.gamenighthub.model.User;
import be.odisee.gamenighthub.repository.UserRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySQLUserRepository implements UserRepository {

    @Override
    public boolean bestaatEmail(String email) {
        String sql = "SELECT COUNT(*) FROM gebruiker WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RepositoryException("kon e-mailadres niet controleren", e);
        }
    }

    @Override
    public User zoekOpEmail(String email) {
        String sql = "SELECT naam, email, wachtwoord_hash FROM gebruiker WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(rs.getString("naam"), rs.getString("email"), rs.getString("wachtwoord_hash"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("kon gebruiker niet opzoeken", e);
        }
    }

    @Override
    public void save(User user) {
        String sql = "INSERT INTO gebruiker (naam, email, wachtwoord_hash) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNaam());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getWachtwoordHash());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("kon gebruiker niet bewaren", e);
        }
    }
}
