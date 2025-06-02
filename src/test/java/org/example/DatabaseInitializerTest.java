package org.example;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseInitializerTest {

    private static Connection connection;

    @BeforeAll
    static void setup() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/przychodnia", "root", "");
            assertNotNull(connection, "Połączenie z bazą nie powinno być nullem");

            // Inicjalizacja bazy danych
            DatabaseInitializer.initializeDatabase(connection);

        } catch (SQLException e) {
            fail("Błąd połączenia z bazą danych: " + e.getMessage());
        }
    }

    @Test
    void testCzyTabelaUzytkownikIstnieje() {
        try (ResultSet rs = connection.getMetaData().getTables(null, null, "Uzytkownik", null)) {
            assertTrue(rs.next(), "Tabela 'Uzytkownik' powinna istnieć po inicjalizacji");
        } catch (SQLException e) {
            fail("Błąd przy sprawdzaniu istnienia tabeli Uzytkownik: " + e.getMessage());
        }
    }

    @Test
    void testCzyZainsertowanoDaneUzytkownik() {
        try (var stmt = connection.createStatement();
             var rs = stmt.executeQuery("SELECT COUNT(*) FROM Uzytkownik")) {

            assertTrue(rs.next());
            int count = rs.getInt(1);
            assertTrue(count > 0, "Tabela Uzytkownik powinna zawierać dane");

        } catch (SQLException e) {
            fail("Błąd przy sprawdzaniu danych w tabeli Uzytkownik: " + e.getMessage());
        }
    }

    @AfterAll
    static void tearDown() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("Błąd przy zamykaniu połączenia: " + e.getMessage());
        }
    }
}