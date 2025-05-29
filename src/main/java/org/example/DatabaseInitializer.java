package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {

    // Główna metoda uruchamiająca proces inicjalizacji bazy danych
    public static void initializeDatabase(Connection conn) {
        // Używamy już istniejącego połączenia, które zostało utworzone w DatabaseConnection
        if (conn != null) {
            try {
                initializeTables(conn);
                updateTableSchemas(conn);
                insertSampleData(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Nie można zainicjalizować bazy danych - brak połączenia.");
        }
    }

    // Tworzy tabele
    private static void initializeTables(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Tworzenie tabel w oddzielnych komendach
            String createUzytkownikTableSQL = "CREATE TABLE IF NOT EXISTS Uzytkownik (" +
                    "id_uzytkownika INT AUTO_INCREMENT PRIMARY KEY, " +
                    "imie VARCHAR(50) NOT NULL, " +
                    "nazwisko VARCHAR(50) NOT NULL, " +
                    "email VARCHAR(100) UNIQUE NOT NULL, " +
                    "haslo VARCHAR(255) NOT NULL, " +
                    "rola ENUM('Administrator', 'Recepcjonista', 'Lekarz') NOT NULL);";  // Dodano 'Lekarz'

            String createLekarzTableSQL = "CREATE TABLE IF NOT EXISTS Lekarz (" +
                    "id_lekarza INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_uzytkownika INT NOT NULL, " +
                    "specjalizacja VARCHAR(100) NOT NULL, " +
                    "FOREIGN KEY (id_uzytkownika) REFERENCES Uzytkownik(id_uzytkownika) ON DELETE CASCADE);";

            String createPacjentTableSQL = "CREATE TABLE IF NOT EXISTS Pacjent (" +
                    "id_pacjenta INT AUTO_INCREMENT PRIMARY KEY, " +
                    "imie VARCHAR(50) NOT NULL, " +
                    "nazwisko VARCHAR(50) NOT NULL, " +
                    "pesel VARCHAR(11) UNIQUE NOT NULL, " +
                    "data_urodzenia DATE NOT NULL, " +
                    "adres TEXT NOT NULL, " +
                    "telefon VARCHAR(15) NOT NULL);";

            String createWizytaTableSQL = "CREATE TABLE IF NOT EXISTS Wizyta (" +
                    "id_wizyty INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_pacjenta INT NOT NULL, " +
                    "id_lekarza INT NOT NULL, " +
                    "data_wizyty DATETIME NOT NULL, " +
                    "notatki TEXT, " +
                    "FOREIGN KEY (id_pacjenta) REFERENCES Pacjent(id_pacjenta) ON DELETE CASCADE, " +
                    "FOREIGN KEY (id_lekarza) REFERENCES Lekarz(id_lekarza) ON DELETE CASCADE);";

            String createReceptaTableSQL = "CREATE TABLE IF NOT EXISTS Recepta (" +
                    "id_recepty INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_wizyty INT NOT NULL, " +
                    "leki TEXT NOT NULL, " +
                    "dawkowanie TEXT NOT NULL, " +
                    "odplatnosc TEXT NOT NULL, " +
                    "uwagi TEXT, " +
                    "FOREIGN KEY (id_wizyty) REFERENCES Wizyta(id_wizyty) ON DELETE CASCADE);";

            String createSkierowanieTableSQL = "CREATE TABLE IF NOT EXISTS Skierowanie (" +
                    "id_skierowania INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_wizyty INT NOT NULL, " +
                    "rozpoznanie TEXT, " +
                    "opis TEXT NOT NULL, " +
                    "FOREIGN KEY (id_wizyty) REFERENCES Wizyta(id_wizyty) ON DELETE CASCADE);";

            String createHarmonogramTableSQL = "CREATE TABLE IF NOT EXISTS Harmonogram (" +
                    "id_harmonogramu INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_lekarza INT NOT NULL, " +
                    "data DATE NOT NULL, " +
                    "godzina_start TIME NOT NULL, " +
                    "godzina_koniec TIME NOT NULL, " +
                    "FOREIGN KEY (id_lekarza) REFERENCES Lekarz(id_lekarza) ON DELETE CASCADE);";

            String createRaportTableSQL = "CREATE TABLE IF NOT EXISTS Raport (" +
                    "id_raportu INT AUTO_INCREMENT PRIMARY KEY, " +
                    "id_lekarza INT NOT NULL, " +
                    "data_utworzenia DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "tresc TEXT NOT NULL, " +
                    "FOREIGN KEY (id_lekarza) REFERENCES Lekarz(id_lekarza) ON DELETE CASCADE);";

            // Wykonanie każdej komendy tworzenia tabeli
            statement.executeUpdate(createUzytkownikTableSQL);
            statement.executeUpdate(createLekarzTableSQL);
            statement.executeUpdate(createPacjentTableSQL);
            statement.executeUpdate(createWizytaTableSQL);
            statement.executeUpdate(createReceptaTableSQL);
            statement.executeUpdate(createSkierowanieTableSQL);
            statement.executeUpdate(createHarmonogramTableSQL);
            statement.executeUpdate(createRaportTableSQL);

            System.out.println("Tabele zostały utworzone.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // przykładowe dane w tabeli
            // Metoda aktualizująca schematy tabel w bazie danych
            private static void updateTableSchemas(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Sprawdzanie i aktualizacja schematów tabel
            // Przykład: Dodanie kolumny 'odplatnosc' do tabeli 'Recepta' jeśli nie istnieje
            try {
                // Najpierw sprawdzamy czy kolumna już istnieje
                statement.executeUpdate("ALTER TABLE Recepta ADD COLUMN IF NOT EXISTS odplatnosc TEXT NOT NULL");

                // Aktualizacja odpłatności dla tabletek na nadciśnienie
                statement.executeUpdate("UPDATE Recepta SET odplatnosc = '30%' WHERE leki = 'Tabletki na nadciśnienie' AND (odplatnosc = '' OR odplatnosc = 'Ryczałt')");

                // Aktualizacja odpłatności dla maści przeciwzapalnej - używamy LIKE dla lepszego dopasowania
                statement.executeUpdate("UPDATE Recepta SET odplatnosc = '50%' WHERE leki LIKE '%Maść przeciwzapalna%'");

                // Sprawdzenie czy są rekordy z maścią przeciwzapalną
                try (java.sql.ResultSet rs = statement.executeQuery("SELECT * FROM Recepta WHERE leki LIKE '%Maść%'")) {
                    if (rs.next()) {
                        System.out.println("Znaleziono rekord z maścią: " + rs.getString("leki") + ", odpłatność: " + rs.getString("odplatnosc"));
                    } else {
                        System.out.println("Nie znaleziono żadnych rekordów z maścią przeciwzapalną!");
                    }
                }

                System.out.println("Aktualizacja schematu tabeli Recepta zakończona sukcesem.");
                System.out.println("Odpłatność dla tabletek na nadciśnienie zaktualizowana.");
                System.out.println("Odpłatność dla maści przeciwzapalnej zaktualizowana (nowa wartość: 50%).");
            } catch (SQLException e) {
                // Obsługa błędu - różne systemy baz danych mogą mieć inne składnie
                if (e.getMessage().contains("Duplicate column") || e.getMessage().contains("column already exists")) {
                    System.out.println("Kolumna 'odplatnosc' już istnieje w tabeli Recepta.");
                } else {
                    // Jeśli to inny błąd, wyświetlamy go
                    System.out.println("Błąd podczas aktualizacji schematu tabeli Recepta: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (SQLException e) {
            System.out.println("Błąd podczas aktualizacji schematów tabel: " + e.getMessage());
            e.printStackTrace();
        }
            }

    private static void insertSampleData(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Wstawianie danych do tabel w osobnych komendach
            String insertUzytkownikDataSQL = "INSERT INTO Uzytkownik (imie, nazwisko, email, haslo, rola) VALUES " +
                    "('Jan', 'Kowalski', 'jan.kowalski@przychodnia.pl', 'haslo123', 'Lekarz')," +
                    "('Anna', 'Nowak', 'anna.nowak@przychodnia.pl', 'haslo456', 'Lekarz')," +
                    "('Andrzej', 'Wazny', 'admin@admin.pl', 'admin1', 'Administrator')," +
                    "('Natalia', 'Konik', 'nataliakonik@email.pl', 'recepcja1', 'Recepcjonista');";

            String insertLekarzDataSQL = "INSERT INTO Lekarz (id_uzytkownika, specjalizacja) VALUES " +
                    "(1, 'Kardiolog'), (2, 'Dermatolog');";

            String insertPacjentDataSQL = "INSERT INTO Pacjent (imie, nazwisko, pesel, data_urodzenia, adres, telefon) VALUES " +
                    "('Piotr', 'Wiśniewski', '92010112345', '1992-01-01', 'Warszawa, ul. Nowa 10', '123456789')," +
                    "('Ewa', 'Dąbrowska', '85050567890', '1985-05-05', 'Kraków, ul. Stara 15', '987654321');";

            String insertWizytaDataSQL = "INSERT INTO Wizyta (id_pacjenta, id_lekarza, data_wizyty, notatki) VALUES " +
                    "(1, 1, '2024-04-01 10:00:00', 'Badanie kontrolne')," +
                    "(2, 2, '2024-04-02 12:00:00', 'Problemy skórne');";            

                                // Sprawdzamy czy istnieją już recepty przed wstawieniem
                                boolean receptyIstnieja = false;
                                try (java.sql.ResultSet rs = statement.executeQuery("SELECT COUNT(*) AS liczba FROM Recepta")) {
                                    if (rs.next() && rs.getInt("liczba") > 0) {
                    receptyIstnieja = true;
                    System.out.println("Recepty już istnieją w bazie danych. Pomijamy wstawianie przykładowych recept.");
                                    }
                                } catch (SQLException e) {
                                    System.out.println("Błąd sprawdzania istnienia recept: " + e.getMessage());
                                }

                                String insertReceptaDataSQL = "INSERT INTO Recepta (id_wizyty, leki, dawkowanie, odplatnosc, uwagi) VALUES " +
                    "(1, 'Tabletki na nadciśnienie', '1 tabletka rano i wieczorem', '30%', 'Nie przyjmować na pusty żołądek')," +
                    "(2, 'Maść przeciwzapalna', 'Stosować 2 razy dziennie', '50%', 'Unikać kontaktu z oczami');";

            String insertSkierowanieDataSQL = "INSERT INTO Skierowanie (id_wizyty, opis) VALUES " +
                    "(1, 'Skierowanie na EKG')," +
                    "(2, 'Skierowanie na badanie alergiczne');";

            String insertHarmonogramDataSQL = "INSERT INTO Harmonogram (id_lekarza, data, godzina_start, godzina_koniec) VALUES " +
                    "(1, '2024-04-01', '08:00:00', '16:00:00')," +
                    "(2, '2024-04-02', '09:00:00', '17:00:00');";

            String insertRaportDataSQL = "INSERT INTO Raport (id_lekarza, data_utworzenia, tresc) VALUES " +
                    "(1, '2024-04-01 18:00:00', 'Raport z badań kardiologicznych.')," +
                    "(2, '2024-04-02 19:00:00', 'Raport dotyczący problemów skórnych.');";

            // Wykonanie komend wstawiania danych
            statement.executeUpdate(insertUzytkownikDataSQL);
            statement.executeUpdate(insertLekarzDataSQL);
            statement.executeUpdate(insertPacjentDataSQL);
            statement.executeUpdate(insertWizytaDataSQL);

            // Wstawiamy recepty tylko jeśli nie istnieją
            if (!receptyIstnieja) {
                statement.executeUpdate(insertReceptaDataSQL);
                System.out.println("Dodano nowe recepty z prawidłowymi odpłatnościami.");
            }

            statement.executeUpdate(insertSkierowanieDataSQL);
            statement.executeUpdate(insertHarmonogramDataSQL);
            statement.executeUpdate(insertRaportDataSQL);

            System.out.println("Przykładowe dane zostały wstawione.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
