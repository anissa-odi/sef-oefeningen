package be.odisee.gamenighthub.repository.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Eén plaats waar staat hoe we met de databank verbinden. */
public final class Database {
    private static final String URL = "jdbc:mysql://localhost:3307/gamenighthub";
    private static final String GEBRUIKER = "root";
    private static final String WACHTWOORD = "geheim";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, GEBRUIKER, WACHTWOORD);
    }
}
