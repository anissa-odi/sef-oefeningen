package be.odisee.gamenighthub.repository.jdbc;

import be.odisee.gamenighthub.model.Game;
import be.odisee.gamenighthub.repository.GameRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySQLGameRepository implements GameRepository {

    @Override
    public Game zoekOpTitel(String titel) {
        String sql = "SELECT titel, min_spelers, max_spelers, speelduur FROM spel WHERE titel = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, titel);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return naarGame(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("kon spel niet opzoeken: " + titel, e);
        }
    }

    @Override
    public List<Game> findAll() {
        String sql = "SELECT titel, min_spelers, max_spelers, speelduur FROM spel ORDER BY titel";
        List<Game> spellen = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                spellen.add(naarGame(rs));
            }
            return spellen;
        } catch (SQLException e) {
            throw new RepositoryException("kon spellen niet ophalen", e);
        }
    }

    private Game naarGame(ResultSet rs) throws SQLException {
        return new Game(
                rs.getString("titel"),
                rs.getInt("min_spelers"),
                rs.getInt("max_spelers"),
                rs.getInt("speelduur"));
    }
}
