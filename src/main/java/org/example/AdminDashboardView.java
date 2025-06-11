package org.example;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdminDashboardView {

    private static Button patientsBtn;
    private static Button usersBtn;
    private static Button manageUsersBtn;

    public static void show(Stage primaryStage, String username) {
        Label title = new Label("👨‍💼 Zalogowano jako admin, " + username + "!");
        title.setFont(new Font("Segoe UI Semibold", 22));
        title.setTextFill(Color.WHITE);

        Button logoutBtn = new Button("🚪 Wyloguj się");
        logoutBtn.setFont(new Font("Segoe UI", 14));
        logoutBtn.setStyle("""
                -fx-background-color: #E74C3C;
                -fx-text-fill: white;
                -fx-background-radius: 6;
                -fx-cursor: hand;
                """);

        HBox topBar = new HBox(20, title, new Region(), logoutBtn);
        HBox.setHgrow(topBar.getChildren().get(1), Priority.ALWAYS);
        topBar.setPadding(new Insets(20));
        topBar.setStyle("-fx-background-color: #2C3E50;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button addPatientBtn = createMenuButton("➕ Dodaj pacjenta");
        Button scheduleVisitBtn = createMenuButton("📅 Umów wizytę");
        patientsBtn = createMenuButton("👥 Pacjenci");
        usersBtn = createMenuButton("👤 Dodaj user");
        manageUsersBtn = createMenuButton("👥 Użytkownicy");
        Button harmonogramyBtn = createMenuButton("📆 Harmonogramy");
        VBox sideMenu = new VBox(20, addPatientBtn, scheduleVisitBtn, patientsBtn, usersBtn, manageUsersBtn, harmonogramyBtn);
        sideMenu.setPadding(new Insets(30));
        sideMenu.setStyle("-fx-background-color: #34495E;");
        sideMenu.setPrefWidth(220);
        sideMenu.setAlignment(Pos.TOP_CENTER);

        StackPane centerContent = new StackPane();
        centerContent.setStyle("-fx-background-color: #ECF0F1;");
        centerContent.setPadding(new Insets(30));
        Label placeholder = new Label("Witaj, wybierz sekcje z menu po lewej stronie.");
        placeholder.setFont(new Font("Segoe UI", 18));
        placeholder.setTextFill(Color.web("#7F8C8D"));
        centerContent.getChildren().add(placeholder);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(sideMenu);
        root.setCenter(centerContent);

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Panel Administratora");
        primaryStage.setMaximized(true);
        primaryStage.show();

        addPatientBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            Label formTitle = new Label("📝 Dodaj nowego pacjenta");
            formTitle.setFont(new Font("Segoe UI Semibold", 24));
            formTitle.setTextFill(Color.web("#2C3E50"));

            GridPane formGrid = new GridPane();
            formGrid.setHgap(20);
            formGrid.setVgap(15);
            formGrid.setPadding(new Insets(20));

            Label imieLabel = new Label("Imię:");
            TextField imieField = new TextField();
            stylPole(imieField);

            Label nazwiskoLabel = new Label("Nazwisko:");
            TextField nazwiskoField = new TextField();
            stylPole(nazwiskoField);

            Label peselLabel = new Label("PESEL (11 cyfr):");
            TextField peselField = new TextField();
            stylPole(peselField);

            Label dataUrodzLabel = new Label("Data urodzenia:");
            DatePicker dataUrodzeniaPicker = new DatePicker();
            dataUrodzeniaPicker.setStyle("-fx-background-radius: 6;");

            Label adresLabel = new Label("Adres:");
            TextField adresField = new TextField();
            stylPole(adresField);

            Label telLabel = new Label("Numer telefonu :");
            TextField telefonField = new TextField();
            stylPole(telefonField);

            formGrid.add(imieLabel, 0, 0);
            formGrid.add(imieField, 1, 0);
            formGrid.add(nazwiskoLabel, 0, 1);
            formGrid.add(nazwiskoField, 1, 1);
            formGrid.add(peselLabel, 0, 2);
            formGrid.add(peselField, 1, 2);
            formGrid.add(dataUrodzLabel, 0, 3);
            formGrid.add(dataUrodzeniaPicker, 1, 3);
            formGrid.add(adresLabel, 0, 4);
            formGrid.add(adresField, 1, 4);
            formGrid.add(telLabel, 0, 5);
            formGrid.add(telefonField, 1, 5);

            Button saveBtn = new Button("💾 Zapisz pacjenta");
            saveBtn.setFont(new Font("Segoe UI", 16));
            saveBtn.setStyle("""
                    -fx-background-color: #27AE60;
                    -fx-text-fill: white;
                    -fx-padding: 10 20;
                    -fx-background-radius: 8;
                    -fx-cursor: hand;
            """);

            Label statusLabel = new Label();
            statusLabel.setFont(new Font("Segoe UI", 14));
            statusLabel.setTextFill(Color.FIREBRICK);

            saveBtn.setOnAction(event -> {
                boolean isValid = true;

                // Walidacja pól
                TextField[] fields = {imieField, nazwiskoField, peselField, adresField, telefonField};
                for (TextField field : fields) {
                    if (field.getText().trim().isEmpty()) {
                        field.setStyle(field.getStyle() + "-fx-border-color: red;");
                        isValid = false;
                    } else {
                        stylPole(field);
                    }
                }
                
                // Walidacja imienia - może zawierać tylko litery
                if (!imieField.getText().isEmpty() && !imieField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                    imieField.setStyle(imieField.getStyle() + "-fx-border-color: red;");
                    statusLabel.setText("❌ Pole Imię może zawierać tylko litery.");
                    isValid = false;
                }
                
                // Walidacja nazwiska - może zawierać tylko litery
                if (!nazwiskoField.getText().isEmpty() && !nazwiskoField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                    nazwiskoField.setStyle(nazwiskoField.getStyle() + "-fx-border-color: red;");
                    statusLabel.setText("❌ Pole Nazwisko może zawierać tylko litery.");
                    isValid = false;
                }
                
                // Walidacja PESEL - musi mieć dokładnie 11 cyfr
                if (peselField.getText().trim().length() != 11 || !peselField.getText().trim().matches("\\d{11}")) {
                    peselField.setStyle(peselField.getStyle() + "-fx-border-color: red;");
                    isValid = false;
                    statusLabel.setText("❌ PESEL musi składać się z dokładnie 11 cyfr.");
                }
                
                // Walidacja numeru telefonu - musi mieć dokładnie 9 cyfr
                if (!telefonField.getText().trim().isEmpty() && (telefonField.getText().trim().length() != 9 || !telefonField.getText().trim().matches("\\d{9}"))) {
                    telefonField.setStyle(telefonField.getStyle() + "-fx-border-color: red;");
                    isValid = false;
                    statusLabel.setText("❌ Numer telefonu musi składać się z dokładnie 9 cyfr.");
                }

                if (dataUrodzeniaPicker.getValue() == null) {
                    dataUrodzeniaPicker.setStyle("-fx-border-color: red;");
                    isValid = false;
                } else {
                    dataUrodzeniaPicker.setStyle("-fx-background-radius: 6;");
                }

                if (isValid) {
                    Pacjent nowyPacjent = new Pacjent(
                            0,
                            imieField.getText(),
                            nazwiskoField.getText(),
                            peselField.getText(),
                            dataUrodzeniaPicker.getValue().toString(),
                            adresField.getText(),
                            telefonField.getText()
                    );

                    PacjentDAO dao = new PacjentDAO();
                    boolean sukces = dao.dodajPacjenta(nowyPacjent);

                    if (sukces) {
                        statusLabel.setTextFill(Color.GREEN);
                        statusLabel.setText("✅ Pacjent został zapisany!");
                        // Wyczyść formularz
                        Arrays.asList(fields).forEach(f -> f.setText(""));
                        dataUrodzeniaPicker.setValue(null);
                    } else {
                        statusLabel.setTextFill(Color.FIREBRICK);
                        PacjentDAO checkDao = new PacjentDAO();
                        if (checkDao.czyPeselIstnieje(peselField.getText())) {
                            statusLabel.setText("❌ Pacjent z podanym numerem PESEL już istnieje w bazie.");
                        } else {
                            statusLabel.setText("❌ Błąd zapisu pacjenta do bazy danych.");
                        }
                    }
                } else {
                    statusLabel.setTextFill(Color.FIREBRICK);
                    // Najpierw sprawdzamy czy wszystkie pola są wypełnione
                    boolean anyEmpty = false;
                    for (TextField field : fields) {
                        if (field.getText().trim().isEmpty()) {
                            anyEmpty = true;
                            break;
                        }
                    }
                    if (anyEmpty || dataUrodzeniaPicker.getValue() == null) {
                        statusLabel.setText("❗ Uzupełnij wszystkie pola.");
                    } else if (peselField.getText().trim().length() != 11 || !peselField.getText().trim().matches("\\d{11}")) {
                        statusLabel.setText("❗ PESEL musi składać się z dokładnie 11 cyfr.");
                    } else if (!imieField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                        statusLabel.setText("❌ Pole Imię może zawierać tylko litery.");
                    } else if (!nazwiskoField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                        statusLabel.setText("❌ Pole Nazwisko może zawierać tylko litery.");
                    } else if (telefonField.getText().trim().length() != 9 || !telefonField.getText().trim().matches("\\d{9}")) {
                        statusLabel.setText("❌ Numer telefonu musi składać się z dokładnie 9 cyfr.");
                    }
                }
            });

            VBox layout = new VBox(25, formTitle, formGrid, saveBtn, statusLabel);
            layout.setAlignment(Pos.TOP_LEFT);
            layout.setPadding(new Insets(40));
            layout.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;");
            layout.setMaxWidth(500);

            centerContent.getChildren().add(layout);
        });

        scheduleVisitBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            // Tytuł sekcji
            Label sectionTitle = new Label("📅 Umów wizytę");
            sectionTitle.setFont(new Font("Segoe UI Semibold", 24));
            sectionTitle.setTextFill(Color.web("#2C3E50"));

            VBox mainContainer = new VBox(15);
            mainContainer.setPadding(new Insets(20));
            mainContainer.setAlignment(Pos.TOP_LEFT);

            // Krok 1: Wybór lekarza
            Label step1Label = new Label("1. Wybierz lekarza:");
            step1Label.setFont(new Font("Segoe UI", 16));

            ComboBox<Lekarz> lekarzComboBox = new ComboBox<>();
            lekarzComboBox.setPrefWidth(350);
            lekarzComboBox.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Lekarz lekarz, boolean empty) {
                    super.updateItem(lekarz, empty);
                    setText(empty || lekarz == null ? null :
                            lekarz.getImie() + " " + lekarz.getNazwisko() + " (" + lekarz.getSpecjalizacja() + ")");
                }
            });

            // Załaduj listę lekarzy
            LekarzDAO lekarzDAO = new LekarzDAO();
            lekarzComboBox.getItems().addAll(lekarzDAO.getAllLekarze());

            // Krok 2: Wybór terminu
            Label step2Label = new Label("2. Wybierz datę i godzinę:");
            step2Label.setFont(new Font("Segoe UI", 16));
            step2Label.setVisible(false);

            HBox dateTimeBox = new HBox(15);
            dateTimeBox.setAlignment(Pos.CENTER_LEFT);

            DatePicker datePicker = new DatePicker();
            datePicker.setPrefWidth(200);
            datePicker.setVisible(false);

            // Przycisk znajdowania najbliższego wolnego terminu
            Button findNextAvailableBtn = new Button("Znajdź najbliższy wolny termin");
            findNextAvailableBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
            findNextAvailableBtn.setVisible(false);
            findNextAvailableBtn.setTooltip(new Tooltip("System znajdzie najbliższy wolny termin dla wybranego lekarza"));

            // Kontener dla godzin
            GridPane hoursGrid = new GridPane();
            hoursGrid.setHgap(8);
            hoursGrid.setVgap(8);
            hoursGrid.setVisible(false);

            // Przechowuje wybraną godzinę
            Button[] selectedHourBtn = {null};
            LocalDateTime[] selectedDateTime = {null};

            dateTimeBox.getChildren().addAll(datePicker, hoursGrid, findNextAvailableBtn);

            // Krok 3: Wyszukiwanie pacjenta
            Label step3Label = new Label("3. Wyszukaj pacjenta (możesz wpisać kilka parametrów oddzielonych spacją):");
            step3Label.setFont(new Font("Segoe UI", 16));
            step3Label.setVisible(false);

            VBox patientBox = new VBox(10);
            patientBox.setVisible(false);

            // Wyszukiwarka pacjentów
            TextField searchField = new TextField();
            searchField.setPromptText("np. Jan Kowalski 850101 lub Warszawa");
            searchField.setPrefWidth(350);

            ListView<Pacjent> patientsList = new ListView<>();
            patientsList.setPrefHeight(200);
            patientsList.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Pacjent pacjent, boolean empty) {
                    super.updateItem(pacjent, empty);
                    if (empty || pacjent == null) {
                        setText(null);
                    } else {
                        setText(pacjent.getImie() + " " + pacjent.getNazwisko() +
                                " | PESEL: " + pacjent.getPesel() +
                                " | Tel: " + pacjent.getTelefon() +
                                " | " + pacjent.getAdres());
                    }
                }
            });

            // Przycisk potwierdzenia
            Button confirmBtn = new Button("Umów wizytę");
            confirmBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");
            confirmBtn.setVisible(false);

            // Status
            Label statusLabel = new Label();

            // Obsługa wyboru lekarza
            lekarzComboBox.setOnAction(event -> {
                if (lekarzComboBox.getValue() != null) {
                    step2Label.setVisible(true);
                    datePicker.setVisible(true);
                    findNextAvailableBtn.setVisible(true);

                    // Załaduj pacjentów
                    PacjentDAO pacjentDAO = new PacjentDAO();
                    patientsList.getItems().setAll(pacjentDAO.getPacjenci());
                }
            });

            // Obsługa przycisku znajdowania najbliższego terminu
            findNextAvailableBtn.setOnAction(event -> {
                Lekarz selectedDoctor = lekarzComboBox.getValue();
                if (selectedDoctor == null) {
                    new Alert(Alert.AlertType.WARNING, "Najpierw wybierz lekarza").showAndWait();
                    return;
                }

                WizytaDAO wizytaDAO = new WizytaDAO();
                LocalDateTime najblizszyWolny = wizytaDAO.znajdzNajblizszyWolnyTermin(
                        selectedDoctor.getId(),
                        LocalDateTime.now()
                );

                if (najblizszyWolny != null) {
                    // Ustaw datę i godzinę
                    datePicker.setValue(najblizszyWolny.toLocalDate());

                    // Symuluj wybór daty, aby załadowały się godziny
                    datePicker.fireEvent(new ActionEvent());

                    // Znajdź i zaznacz odpowiedni przycisk z godziną
                    Platform.runLater(() -> {
                        for (Node node : hoursGrid.getChildren()) {
                            if (node instanceof Button) {
                                Button hourBtn = (Button) node;
                                if (hourBtn.getText().equals(najblizszyWolny.toLocalTime().toString().substring(0, 5))) {
                                    hourBtn.fire();
                                    break;
                                }
                            }
                        }
                    });
                } else {
                    new Alert(Alert.AlertType.INFORMATION, "Nie znaleziono wolnego terminu").showAndWait();
                }
            });

            // Filtrowanie pacjentów z wieloma parametrami
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                String[] searchTerms = newVal.toLowerCase().split("\\s+");
                List<Pacjent> filtered = new PacjentDAO().getPacjenci().stream()
                        .filter(p -> {
                            boolean matchesAll = true;
                            for (String term : searchTerms) {
                                if (!term.isEmpty()) {
                                    matchesAll &= p.getImie().toLowerCase().contains(term) ||
                                            p.getNazwisko().toLowerCase().contains(term) ||
                                            p.getPesel().contains(term) ||
                                            p.getTelefon().contains(term) ||
                                            p.getAdres().toLowerCase().contains(term);
                                }
                            }
                            return matchesAll;
                        })
                        .collect(Collectors.toList());
                patientsList.getItems().setAll(filtered);
            });

            // Obsługa wyboru daty - sprawdza tylko terminy dla wybranego lekarza (po ID)
            datePicker.setOnAction(event -> {
                if (datePicker.getValue() != null && lekarzComboBox.getValue() != null) {
                    LocalDate selectedDate = datePicker.getValue();
                    LocalDate today = LocalDate.now();

                    // Walidacja daty - nie może być w przeszłości
                    if (selectedDate.isBefore(today)) {
                        new Alert(Alert.AlertType.WARNING, "Nie można umówić wizyty na przeszłą datę!").showAndWait();
                        datePicker.setValue(null);
                        hoursGrid.setVisible(false);
                        return;
                    }

                    // Sprawdź czy lekarz pracuje w wybranym dniu
                    HarmonogramDAO harmonogramDAO = new HarmonogramDAO();
                    if (!harmonogramDAO.czyLekarzPracuje(lekarzComboBox.getValue().getId(), selectedDate)) {
                        new Alert(Alert.AlertType.WARNING, "Lekarz nie przyjmuje w wybranym dniu").showAndWait();
                        datePicker.setValue(null);
                        hoursGrid.setVisible(false);
                        return;
                    }

                    // Pobierz godziny pracy lekarza
                    LocalTime[] godzinyPracy = harmonogramDAO.getGodzinyPracy(
                            lekarzComboBox.getValue().getId(),
                            selectedDate
                    );

                    if (godzinyPracy == null) {
                        new Alert(Alert.AlertType.WARNING, "Brak danych o godzinach pracy lekarza").showAndWait();
                        datePicker.setValue(null);
                        hoursGrid.setVisible(false);
                        return;
                    }

                    hoursGrid.getChildren().clear();
                    selectedHourBtn[0] = null;
                    selectedDateTime[0] = null;

                    Lekarz lekarz = lekarzComboBox.getValue();
                    LocalDate date = datePicker.getValue();

                    // Pobierz zajęte terminy tylko dla tego lekarza
                    WizytaDAO wizytaDAO = new WizytaDAO();
                    List<Wizyta> appointments = wizytaDAO.getWizytyLekarza(
                            lekarz.getId(),
                            date.atStartOfDay(),
                            date.atTime(23, 59, 59)
                    );

                    // Generuj godziny wizyt zgodnie z harmonogramem pracy lekarza
                    int row = 0, col = 0;
                    for (LocalTime time = godzinyPracy[0];
                         time.isBefore(godzinyPracy[1]);
                         time = time.plusMinutes(30)) {

                        LocalDateTime dateTime = date.atTime(time);
                        boolean isTaken = appointments.stream()
                                .anyMatch(a -> a.getDataWizyty().equals(dateTime));

                        Button hourBtn = new Button(time.toString());
                        hourBtn.setPrefSize(80, 35);
                        hourBtn.setDisable(isTaken);

                        if (isTaken) {
                            hourBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
                            hourBtn.setTooltip(new Tooltip("Termin zajęty"));
                        } else {
                            hourBtn.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");

                            hourBtn.setOnAction(ev -> {
                                if (selectedHourBtn[0] != null) {
                                    selectedHourBtn[0].setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white;");
                                }
                                hourBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold;");
                                selectedHourBtn[0] = hourBtn;
                                selectedDateTime[0] = dateTime;

                                // Pokaż krok 3
                                step3Label.setVisible(true);
                                patientBox.setVisible(true);
                                confirmBtn.setVisible(patientsList.getSelectionModel().getSelectedItem() != null);
                            });
                        }

                        hoursGrid.add(hourBtn, col++, row);
                        if (col > 3) { col = 0; row++; }
                    }

                    hoursGrid.setVisible(true);
                }
            });

            // Obsługa wyboru pacjenta
            patientsList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                confirmBtn.setVisible(newVal != null && selectedDateTime[0] != null);
            });

            // Obsługa potwierdzenia wizyty
            confirmBtn.setOnAction(event -> {
                Pacjent selectedPatient = patientsList.getSelectionModel().getSelectedItem();
                Lekarz selectedDoctor = lekarzComboBox.getValue();

                if (selectedPatient == null || selectedDoctor == null || selectedDateTime[0] == null) {
                    statusLabel.setText("Wypełnij wszystkie pola!");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                Wizyta wizyta = new Wizyta(0, selectedPatient.getId(), selectedDoctor.getId(), selectedDateTime[0]);
                WizytaDAO wizytaDAO = new WizytaDAO();

                if (wizytaDAO.dodajWizyte(wizyta)) {
                    statusLabel.setText("Wizyta umówiona!\n" +
                            "Lekarz: " + selectedDoctor.getImie() + " " + selectedDoctor.getNazwisko() + "\n" +
                            "Pacjent: " + selectedPatient.getImie() + " " + selectedPatient.getNazwisko() + "\n" +
                            "Termin: " + selectedDateTime[0].toLocalDate() + " " + selectedDateTime[0].toLocalTime());
                    statusLabel.setTextFill(Color.GREEN);

                    // Reset formularza
                    lekarzComboBox.getSelectionModel().clearSelection();
                    datePicker.setValue(null);
                    patientsList.getSelectionModel().clearSelection();
                    searchField.clear();
                    hoursGrid.getChildren().clear();

                    step2Label.setVisible(false);
                    step3Label.setVisible(false);
                    datePicker.setVisible(false);
                    hoursGrid.setVisible(false);
                    patientBox.setVisible(false);
                    confirmBtn.setVisible(false);
                    findNextAvailableBtn.setVisible(false);
                } else {
                    statusLabel.setText("Błąd podczas umawiania wizyty!");
                    statusLabel.setTextFill(Color.RED);
                }
            });

            // Składanie interfejsu
            patientBox.getChildren().addAll(searchField, patientsList);
            mainContainer.getChildren().addAll(
                    sectionTitle,
                    step1Label,
                    lekarzComboBox,
                    step2Label,
                    dateTimeBox,
                    step3Label,
                    patientBox,
                    confirmBtn,
                    statusLabel
            );
            centerContent.getChildren().add(mainContainer);
        });

        patientsBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            // Pole tekstowe do wyszukiwania
            TextField searchField = new TextField();
            searchField.setPromptText("Wyszukaj pacjenta po imieniu, nazwisku, adresie, PESEL...");
            searchField.setPrefWidth(300);

            // Lista pacjentów z bazy danych
            PacjentDAO pacjentDAO = new PacjentDAO();
            List<Pacjent> pacjenci = pacjentDAO.getPacjenci();

            VBox listContainer = new VBox(10);
            listContainer.setPadding(new Insets(20));

            // Dodawanie pacjentów do kontenera od razu po załadowaniu widoku
            pacjenci.forEach(pacjent -> {
                VBox pacjentBox = new VBox(5);
                pacjentBox.setStyle("-fx-border-color: #ccc; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10; -fx-background-color: white;");
                Label infoLabel = new Label(
                        "Imię: " + pacjent.getImie() + "\n" +
                                "Nazwisko: " + pacjent.getNazwisko() + "\n" +
                                "PESEL: " + pacjent.getPesel() + "\n" +
                                "Data urodzenia: " + pacjent.getDataUrodzenia() + "\n" +
                                "Adres: " + pacjent.getAdres() + "\n" +
                                "Telefon: " + pacjent.getTelefon()
                );
                infoLabel.setFont(new Font("Segoe UI", 14));

                Button edytujBtn = new Button("Edytuj");
                Button usunBtn = new Button("Usuń");
                Button wizytyBtn = new Button("Pokaż wizyty");

                // Stylowanie przycisków
                edytujBtn.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white;");
                usunBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
                wizytyBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");

                edytujBtn.setOnAction(ev -> {
                    pokazFormularzEdycji(centerContent, pacjent);
                });

                usunBtn.setOnAction(ev -> {
                    boolean success = pacjentDAO.usunPacjenta(pacjent.getId());
                    if (success) {
                        patientsBtn.fire(); // Odśwież widok
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Nie udało się usunąć pacjenta.").showAndWait();
                    }
                });

                wizytyBtn.setOnAction(ev -> {
                    pokazWizytyPacjenta(centerContent, pacjent);
                });

                HBox btns = new HBox(10, edytujBtn, usunBtn, wizytyBtn);
                pacjentBox.getChildren().addAll(infoLabel, btns);
                listContainer.getChildren().add(pacjentBox);
            });

            // Funkcja do filtrowania pacjentów
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                listContainer.getChildren().clear();

                String[] queryParts = newValue.toLowerCase().split("\\s+");

                List<Pacjent> filteredPacjenci = pacjenci.stream()
                        .filter(p -> {
                            boolean matches = true;
                            for (String part : queryParts) {
                                matches &= p.getImie().toLowerCase().contains(part) ||
                                        p.getNazwisko().toLowerCase().contains(part) ||
                                        p.getAdres().toLowerCase().contains(part) ||
                                        p.getPesel().toLowerCase().contains(part);
                            }
                            return matches;
                        })
                        .collect(Collectors.toList());

                // Dodawanie pacjentów do kontenera po filtracji
                filteredPacjenci.forEach(pacjent -> {
                    VBox pacjentBox = new VBox(5);
                    pacjentBox.setStyle("-fx-border-color: #ccc; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10; -fx-background-color: white;");
                    Label infoLabel = new Label(
                            "Imię: " + pacjent.getImie() + "\n" +
                                    "Nazwisko: " + pacjent.getNazwisko() + "\n" +
                                    "PESEL: " + pacjent.getPesel() + "\n" +
                                    "Data urodzenia: " + pacjent.getDataUrodzenia() + "\n" +
                                    "Adres: " + pacjent.getAdres() + "\n" +
                                    "Telefon: " + pacjent.getTelefon()
                    );
                    infoLabel.setFont(new Font("Segoe UI", 14));

                    Button edytujBtn = new Button("Edytuj");
                    Button usunBtn = new Button("Usuń");
                    Button wizytyBtn = new Button("Pokaż wizyty");

                    // Stylowanie przycisków
                    edytujBtn.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white;");
                    usunBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
                    wizytyBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");

                    edytujBtn.setOnAction(ev -> {
                        pokazFormularzEdycji(centerContent, pacjent);
                    });

                    usunBtn.setOnAction(ev -> {
                        boolean success = pacjentDAO.usunPacjenta(pacjent.getId());
                        if (success) {
                            patientsBtn.fire(); // Odśwież widok
                        } else {
                            new Alert(Alert.AlertType.ERROR, "Nie udało się usunąć pacjenta.").showAndWait();
                        }
                    });

                    wizytyBtn.setOnAction(ev -> {
                        pokazWizytyPacjenta(centerContent, pacjent);
                    });

                    HBox btns = new HBox(10, edytujBtn, usunBtn, wizytyBtn);
                    pacjentBox.getChildren().addAll(infoLabel, btns);
                    listContainer.getChildren().add(pacjentBox);
                });
            });

            ScrollPane scrollPane = new ScrollPane(listContainer);
            scrollPane.setFitToWidth(true);

            VBox mainContainer = new VBox(10, searchField, scrollPane);
            centerContent.getChildren().add(mainContainer);
        });


        // Nowa funkcjonalność - dodawanie użytkownika
        usersBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            Label formTitle = new Label("👤 Dodaj nowego użytkownika");
            formTitle.setFont(new Font("Segoe UI Semibold", 24));
            formTitle.setTextFill(Color.web("#2C3E50"));

            GridPane formGrid = new GridPane();
            formGrid.setHgap(20);
            formGrid.setVgap(15);
            formGrid.setPadding(new Insets(20));

            // Pola formularza
            Label imieLabel = new Label("Imię:");
            TextField imieField = new TextField();
            stylPole(imieField);

            Label nazwiskoLabel = new Label("Nazwisko:");
            TextField nazwiskoField = new TextField();
            stylPole(nazwiskoField);

            Label emailLabel = new Label("E-mail:");
            TextField emailField = new TextField();
            stylPole(emailField);

            Label hasloLabel = new Label("Hasło:");
            PasswordField hasloField = new PasswordField();
            stylPole(hasloField);

            Label rolaLabel = new Label("Rola:");
            ComboBox<String> rolaComboBox = new ComboBox<>();
            rolaComboBox.getItems().addAll("Administrator", "Recepcjonista", "Lekarz");
            rolaComboBox.setPrefWidth(250);
            rolaComboBox.setStyle("-fx-background-radius: 6;");

            Label specjalizacjaLabel = new Label("Specjalizacja:");
            TextField specjalizacjaField = new TextField();
            stylPole(specjalizacjaField);
            specjalizacjaField.setVisible(false); // Początkowo ukryte

            // Obsługa zmiany roli - pokaż pole specjalizacji tylko dla lekarza
            rolaComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                specjalizacjaField.setVisible("Lekarz".equals(newVal));
                specjalizacjaLabel.setVisible("Lekarz".equals(newVal));
            });

            // Układanie formularza
            formGrid.add(imieLabel, 0, 0);
            formGrid.add(imieField, 1, 0);
            formGrid.add(nazwiskoLabel, 0, 1);
            formGrid.add(nazwiskoField, 1, 1);
            formGrid.add(emailLabel, 0, 2);
            formGrid.add(emailField, 1, 2);
            formGrid.add(hasloLabel, 0, 3);
            formGrid.add(hasloField, 1, 3);
            formGrid.add(rolaLabel, 0, 4);
            formGrid.add(rolaComboBox, 1, 4);
            formGrid.add(specjalizacjaLabel, 0, 5);
            formGrid.add(specjalizacjaField, 1, 5);

            Button saveBtn = new Button("💾 Zapisz użytkownika");
            saveBtn.setFont(new Font("Segoe UI", 16));
            saveBtn.setStyle("""
                    -fx-background-color: #27AE60;
                    -fx-text-fill: white;
                    -fx-padding: 10 20;
                    -fx-background-radius: 8;
                    -fx-cursor: hand;
            """);

            Label statusLabel = new Label();
            statusLabel.setFont(new Font("Segoe UI", 14));
            statusLabel.setTextFill(Color.FIREBRICK);

            saveBtn.setOnAction(event -> {
                boolean isValid = true;

                // Walidacja pól
                TextField[] fields = {imieField, nazwiskoField, emailField, hasloField};
                for (TextField field : fields) {
                    if (field.getText().trim().isEmpty()) {
                        field.setStyle(field.getStyle() + "-fx-border-color: red;");
                        isValid = false;
                    } else {
                        stylPole(field);
                    }
                }

                if (rolaComboBox.getValue() == null) {
                    rolaComboBox.setStyle("-fx-border-color: red;");
                    isValid = false;
                } else {
                    rolaComboBox.setStyle("-fx-background-radius: 6;");
                }

                if ("Lekarz".equals(rolaComboBox.getValue())) {
                    if (specjalizacjaField.getText().trim().isEmpty()) {
                        specjalizacjaField.setStyle(specjalizacjaField.getStyle() + "-fx-border-color: red;");
                        isValid = false;
                    } else {
                        stylPole(specjalizacjaField);
                    }
                }

                // Walidacja imienia - może zawierać tylko litery
                if (!imieField.getText().isEmpty() && !imieField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                    imieField.setStyle(imieField.getStyle() + "-fx-border-color: red;");
                    statusLabel.setTextFill(Color.FIREBRICK);
                    statusLabel.setText("❌ Pole Imię może zawierać tylko litery.");
                    isValid = false;
                }
                
                // Walidacja nazwiska - może zawierać tylko litery
                if (!nazwiskoField.getText().isEmpty() && !nazwiskoField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                    nazwiskoField.setStyle(nazwiskoField.getStyle() + "-fx-border-color: red;");
                    statusLabel.setTextFill(Color.FIREBRICK);
                    statusLabel.setText("❌ Pole Nazwisko może zawierać tylko litery.");
                    isValid = false;
                }
                
                if (isValid) {
                    try {
                        // Najpierw dodaj użytkownika
                        UzytkownikDAO uzytkownikDAO = new UzytkownikDAO();
                        boolean sukces = uzytkownikDAO.dodajUzytkownika(
                                imieField.getText(),
                                nazwiskoField.getText(),
                                emailField.getText(),
                                hasloField.getText(),
                                rolaComboBox.getValue()
                        );

                        if (sukces && "Lekarz".equals(rolaComboBox.getValue())) {
                            // Jeśli to lekarz, dodaj też do tabeli Lekarz
                            LekarzDAO lekarzDAO = new LekarzDAO();
                            int idUzytkownika = uzytkownikDAO.pobierzIdUzytkownika(emailField.getText());
                            if (idUzytkownika != -1) {
                                lekarzDAO.dodajLekarza(idUzytkownika, specjalizacjaField.getText());
                            }
                        }

                        if (sukces) {
                            statusLabel.setTextFill(Color.GREEN);
                            statusLabel.setText("✅ Użytkownik został zapisany!");
                            // Wyczyść formularz
                            Arrays.asList(fields).forEach(f -> f.setText(""));
                            rolaComboBox.getSelectionModel().clearSelection();
                            specjalizacjaField.clear();
                        } else {
                            statusLabel.setTextFill(Color.FIREBRICK);
                            statusLabel.setText("❌ Błąd zapisu użytkownika do bazy danych.");
                        }
                    } catch (Exception ex) {
                        statusLabel.setTextFill(Color.FIREBRICK);
                        statusLabel.setText("❌ Błąd: " + ex.getMessage());
                    }
                } else if (!imieField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                    statusLabel.setTextFill(Color.FIREBRICK);
                    statusLabel.setText("❌ Pole Imię może zawierać tylko litery.");
                } else if (!nazwiskoField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                    statusLabel.setTextFill(Color.FIREBRICK);
                    statusLabel.setText("❌ Pole Nazwisko może zawierać tylko litery.");
                } else {
                    statusLabel.setTextFill(Color.FIREBRICK);
                    statusLabel.setText("❗ Uzupełnij wszystkie wymagane pola.");
                }
            });

            VBox layout = new VBox(25, formTitle, formGrid, saveBtn, statusLabel);
            layout.setAlignment(Pos.TOP_LEFT);
            layout.setPadding(new Insets(40));
            layout.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;");
            layout.setMaxWidth(500);

            centerContent.getChildren().add(layout);
        });

        logoutBtn.setOnAction(e -> {
            primaryStage.setMaximized(false);
            LoginView.show(primaryStage);
        });
        manageUsersBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            // Pole tekstowe do wyszukiwania
            TextField searchField = new TextField();
            searchField.setPromptText("Wyszukaj użytkownika po imieniu, nazwisku, emailu...");
            searchField.setPrefWidth(300);

            // Lista użytkowników z bazy danych
            UzytkownikDAO uzytkownikDAO = new UzytkownikDAO();
            List<Uzytkownik> uzytkownicy = uzytkownikDAO.getAllUzytkownicy();

            VBox listContainer = new VBox(10);
            listContainer.setPadding(new Insets(20));

            // Dodawanie użytkowników do kontenera od razu po załadowaniu widoku
            uzytkownicy.forEach(uzytkownik -> {
                VBox userBox = new VBox(5);
                userBox.setStyle("-fx-border-color: #ccc; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10; -fx-background-color: white;");
                Label infoLabel = new Label(
                        "Imię: " + uzytkownik.getImie() + "\n" +
                                "Nazwisko: " + uzytkownik.getNazwisko() + "\n" +
                                "Email: " + uzytkownik.getEmail() + "\n" +
                                "Rola: " + uzytkownik.getRola()
                );
                infoLabel.setFont(new Font("Segoe UI", 14));

                Button usunBtn = new Button("Usuń");
                usunBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
                
                // Nowy przycisk "Edytuj"
                Button edytujBtn = new Button("Edytuj");
                edytujBtn.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white;");

                usunBtn.setOnAction(ev -> {
                    // Sprawdzenie czy użytkownik nie próbuje usunąć swojego własnego konta
                    if (uzytkownik.getEmail().equals(username)) {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Operacja niedozwolona");
                        alert.setHeaderText(null);
                        alert.setContentText("Nie możesz usunąć swojego własnego konta!");
                        alert.showAndWait();
                        return;
                    }
                    
                    boolean success = uzytkownikDAO.usunUzytkownika(uzytkownik.getId());
                    if (success) {
                        manageUsersBtn.fire(); // Odśwież widok
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Nie udało się usunąć użytkownika.").showAndWait();
                    }
                });
                
                // Obsługa przycisku "Edytuj"
                edytujBtn.setOnAction(ev -> {
                    pokazFormularzEdycjiUzytkownika(centerContent, uzytkownik, manageUsersBtn);
                });

                HBox btns = new HBox(10, edytujBtn, usunBtn);
                userBox.getChildren().addAll(infoLabel, btns);
                listContainer.getChildren().add(userBox);
            });

            // Funkcja do filtrowania użytkowników
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                listContainer.getChildren().clear();

                String[] queryParts = newValue.toLowerCase().split("\\s+");

                List<Uzytkownik> filteredUzytkownicy = uzytkownicy.stream()
                        .filter(u -> {
                            boolean matches = true;
                            for (String part : queryParts) {
                                matches &= u.getImie().toLowerCase().contains(part) ||
                                        u.getNazwisko().toLowerCase().contains(part) ||
                                        u.getEmail().toLowerCase().contains(part) ||
                                        u.getRola().toLowerCase().contains(part);
                            }
                            return matches;
                        })
                        .collect(Collectors.toList());

                // Dodawanie użytkowników do kontenera po filtracji
                filteredUzytkownicy.forEach(uzytkownik -> {
                    VBox userBox = new VBox(5);
                    userBox.setStyle("-fx-border-color: #ccc; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10; -fx-background-color: white;");
                    Label infoLabel = new Label(
                            "Imię: " + uzytkownik.getImie() + "\n" +
                                    "Nazwisko: " + uzytkownik.getNazwisko() + "\n" +
                                    "Email: " + uzytkownik.getEmail() + "\n" +
                                    "Rola: " + uzytkownik.getRola()
                    );
                    infoLabel.setFont(new Font("Segoe UI", 14));

                    Button usunBtn = new Button("Usuń");
                    usunBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
                    
                    // Nowy przycisk "Edytuj" również w wynikach wyszukiwania
                    Button edytujBtn = new Button("Edytuj");
                    edytujBtn.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white;");

                    usunBtn.setOnAction(ev -> {
                        // Sprawdzenie czy użytkownik nie próbuje usunąć swojego własnego konta
                        if (uzytkownik.getEmail().equals(username)) {
                            Alert alert = new Alert(Alert.AlertType.WARNING);
                            alert.setTitle("Operacja niedozwolona");
                            alert.setHeaderText(null);
                            alert.setContentText("Nie możesz usunąć swojego własnego konta!");
                            alert.showAndWait();
                            return;
                        }
                        
                        boolean success = uzytkownikDAO.usunUzytkownika(uzytkownik.getId());
                        if (success) {
                            manageUsersBtn.fire(); // Odśwież widok
                        } else {
                            new Alert(Alert.AlertType.ERROR, "Nie udało się usunąć użytkownika.").showAndWait();
                        }
                    });
                    
                    // Obsługa przycisku "Edytuj"
                    edytujBtn.setOnAction(ev -> {
                        pokazFormularzEdycjiUzytkownika(centerContent, uzytkownik, manageUsersBtn);
                    });

                    HBox btns = new HBox(10, edytujBtn, usunBtn);
                    userBox.getChildren().addAll(infoLabel, btns);
                    listContainer.getChildren().add(userBox);
                });
            });

            ScrollPane scrollPane = new ScrollPane(listContainer);
            scrollPane.setFitToWidth(true);

            VBox mainContainer = new VBox(10, searchField, scrollPane);
            centerContent.getChildren().add(mainContainer);
        });


        harmonogramyBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            Label sectionTitle = new Label("📆 Zarządzanie harmonogramami lekarzy");
            sectionTitle.setFont(new Font("Segoe UI Semibold", 24));
            sectionTitle.setTextFill(Color.web("#2C3E50"));

            // Panel wyboru lekarza
            HBox lekarzSelectionPane = new HBox(15);
            lekarzSelectionPane.setAlignment(Pos.CENTER_LEFT);

            Label lekarzLabel = new Label("Wybierz lekarza:");
            lekarzLabel.setFont(new Font("Segoe UI", 14));

            ComboBox<Lekarz> lekarzComboBox = new ComboBox<>();
            lekarzComboBox.setPrefWidth(300);
            lekarzComboBox.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Lekarz lekarz, boolean empty) {
                    super.updateItem(lekarz, empty);
                    setText(empty || lekarz == null ? null :
                            lekarz.getImie() + " " + lekarz.getNazwisko() + " (" + lekarz.getSpecjalizacja() + ")");
                }
            });

            // Załaduj lekarzy
            LekarzDAO lekarzDAO = new LekarzDAO();
            lekarzComboBox.getItems().addAll(lekarzDAO.getAllLekarze());

            lekarzSelectionPane.getChildren().addAll(lekarzLabel, lekarzComboBox);

            // Tabela harmonogramów
            TableView<Harmonogram> harmonogramTable = new TableView<>();
            harmonogramTable.setPlaceholder(new Label("Wybierz lekarza, aby zobaczyć jego harmonogram"));
            harmonogramTable.setPrefHeight(300);

            TableColumn<Harmonogram, LocalDate> dataColumn = new TableColumn<>("Data");
            dataColumn.setCellValueFactory(new PropertyValueFactory<>("data"));
            dataColumn.setPrefWidth(150);

            TableColumn<Harmonogram, LocalTime> startColumn = new TableColumn<>("Godzina rozpoczęcia");
            startColumn.setCellValueFactory(new PropertyValueFactory<>("godzinaStart"));
            startColumn.setPrefWidth(150);

            TableColumn<Harmonogram, LocalTime> koniecColumn = new TableColumn<>("Godzina zakończenia");
            koniecColumn.setCellValueFactory(new PropertyValueFactory<>("godzinaKoniec"));
            koniecColumn.setPrefWidth(150);

            harmonogramTable.getColumns().addAll(dataColumn, startColumn, koniecColumn);

            // Panel dodawania nowego harmonogramu
            TitledPane addHarmonogramPane = new TitledPane();
            addHarmonogramPane.setText("Dodaj nowy harmonogram");
            addHarmonogramPane.setExpanded(false);

            GridPane addForm = new GridPane();
            addForm.setHgap(15);
            addForm.setVgap(10);
            addForm.setPadding(new Insets(15));

            Label dataLabel = new Label("Data:");
            DatePicker dataPicker = new DatePicker();

            Label startLabel = new Label("Godzina rozpoczęcia:");
            ComboBox<String> startHourCombo = new ComboBox<>();
            for (int i = 8; i <= 20; i++) {
                startHourCombo.getItems().add(String.format("%02d:00", i));
                startHourCombo.getItems().add(String.format("%02d:30", i));
            }

            Label koniecLabel = new Label("Godzina zakończenia:");
            ComboBox<String> koniecHourCombo = new ComboBox<>();
            for (int i = 8; i <= 20; i++) {
                koniecHourCombo.getItems().add(String.format("%02d:00", i));
                koniecHourCombo.getItems().add(String.format("%02d:30", i));
            }

            CheckBox multiDayCheckbox = new CheckBox("Dodaj dla zakresu dat");

            Label endDateLabel = new Label("Data końcowa:");
            DatePicker endDatePicker = new DatePicker();
            endDatePicker.setDisable(true);

            multiDayCheckbox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                endDatePicker.setDisable(!newVal);
            });

            Button addButton = new Button("Dodaj do harmonogramu");
            addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");

            addForm.add(dataLabel, 0, 0);
            addForm.add(dataPicker, 1, 0);
            addForm.add(startLabel, 0, 1);
            addForm.add(startHourCombo, 1, 1);
            addForm.add(koniecLabel, 0, 2);
            addForm.add(koniecHourCombo, 1, 2);
            addForm.add(multiDayCheckbox, 0, 3, 2, 1);
            addForm.add(endDateLabel, 0, 4);
            addForm.add(endDatePicker, 1, 4);
            addForm.add(addButton, 1, 5);

            addHarmonogramPane.setContent(addForm);

            // Przycisk usuwania harmonogramu
            Button deleteButton = new Button("Usuń wybrany dzień");
            deleteButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
            deleteButton.setDisable(true);

            harmonogramTable.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldValue, newValue) -> deleteButton.setDisable(newValue == null));

            HBox controlsBox = new HBox(10, deleteButton);
            controlsBox.setPadding(new Insets(10, 0, 0, 0));

            // Załadowanie harmonogramu po wyborze lekarza
            lekarzComboBox.setOnAction(event -> {
                Lekarz selectedLekarz = lekarzComboBox.getValue();
                if (selectedLekarz != null) {
                    HarmonogramDAO harmonogramDAO = new HarmonogramDAO();
                    List<Harmonogram> harmonogramy = harmonogramDAO.getHarmonogramLekarza(selectedLekarz.getId());
                    harmonogramTable.setItems(FXCollections.observableArrayList(harmonogramy));
                }
            });

            // Obsługa dodawania harmonogramu
            addButton.setOnAction(event -> {
                Lekarz selectedLekarz = lekarzComboBox.getValue();
                if (selectedLekarz == null) {
                    showAlert("Błąd", "Wybierz lekarza", Alert.AlertType.WARNING);
                    return;
                }

                LocalDate startDate = dataPicker.getValue();
                if (startDate == null) {
                    showAlert("Błąd", "Wybierz datę", Alert.AlertType.WARNING);
                    return;
                }

                String startTimeStr = startHourCombo.getValue();
                String endTimeStr = koniecHourCombo.getValue();
                if (startTimeStr == null || endTimeStr == null) {
                    showAlert("Błąd", "Wybierz godziny pracy", Alert.AlertType.WARNING);
                    return;
                }

                LocalTime startTime = LocalTime.parse(startTimeStr);
                LocalTime endTime = LocalTime.parse(endTimeStr);

                if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
                    showAlert("Błąd", "Godzina rozpoczęcia musi być wcześniejsza niż zakończenia", Alert.AlertType.WARNING);
                    return;
                }

                if (multiDayCheckbox.isSelected()) {
                    LocalDate endDate = endDatePicker.getValue();
                    if (endDate == null) {
                        showAlert("Błąd", "Wybierz datę końcową", Alert.AlertType.WARNING);
                        return;
                    }

                    if (endDate.isBefore(startDate)) {
                        showAlert("Błąd", "Data końcowa nie może być wcześniejsza niż początkowa", Alert.AlertType.WARNING);
                        return;
                    }

                    // Dodaj harmonogram dla zakresu dat
                    HarmonogramDAO dao = new HarmonogramDAO();
                    boolean allSuccess = true;

                    for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                        // Pomijamy weekendy
                        if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                            if (!dao.dodajHarmonogram(selectedLekarz.getId(), date, startTime, endTime)) {
                                allSuccess = false;
                            }
                        }
                    }

                    if (allSuccess) {
                        showAlert("Sukces", "Harmonogram został dodany dla wybranego zakresu dat", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Ostrzeżenie", "Nie wszystkie dni zostały dodane do harmonogramu", Alert.AlertType.WARNING);
                    }
                } else {
                    // Dodaj harmonogram dla pojedynczego dnia
                    HarmonogramDAO dao = new HarmonogramDAO();
                    if (dao.dodajHarmonogram(selectedLekarz.getId(), startDate, startTime, endTime)) {
                        showAlert("Sukces", "Dodano dzień pracy do harmonogramu", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Błąd", "Nie udało się dodać dnia pracy", Alert.AlertType.ERROR);
                    }
                }

                // Odśwież harmonogram
                lekarzComboBox.fireEvent(new ActionEvent());
            });

            // Obsługa usuwania harmonogramu
            deleteButton.setOnAction(event -> {
                Harmonogram selected = harmonogramTable.getSelectionModel().getSelectedItem();
                if (selected == null) return;

                Lekarz selectedLekarz = lekarzComboBox.getValue();
                if (selectedLekarz == null) return;

                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Potwierdzenie");
                confirmAlert.setHeaderText("Usuwanie dnia pracy");
                confirmAlert.setContentText("Czy na pewno chcesz usunąć wybrany dzień z harmonogramu?");

                Optional<ButtonType> result = confirmAlert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    HarmonogramDAO dao = new HarmonogramDAO();
                    if (dao.usunHarmonogram(selected.getIdLekarza(), selected.getData())) {
                        lekarzComboBox.fireEvent(new ActionEvent()); // Odśwież
                        showAlert("Sukces", "Usunięto dzień pracy z harmonogramu", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Błąd", "Nie udało się usunąć dnia pracy", Alert.AlertType.ERROR);
                    }
                }
            });

            VBox container = new VBox(15);
            container.setPadding(new Insets(20));
            container.getChildren().addAll(
                    sectionTitle,
                    lekarzSelectionPane,
                    harmonogramTable,
                    controlsBox,
                    addHarmonogramPane
            );

            ScrollPane scrollPane = new ScrollPane(container);
            scrollPane.setFitToWidth(true);

            centerContent.getChildren().add(scrollPane);
        });
    }

    public static Alert showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        return alert;
    }

    public static void pokazWizytyPacjenta(StackPane centerContent, Pacjent pacjent) {
        centerContent.getChildren().clear();

        Label title = new Label("📅 Wizyty pacjenta: " + pacjent.getImie() + " " + pacjent.getNazwisko());
        title.setFont(new Font("Segoe UI Semibold", 24));
        title.setTextFill(Color.web("#2C3E50"));

        // Pobierz wizyty pacjenta z bazy danych
        WizytaDAO wizytaDAO = new WizytaDAO();
        List<Wizyta> wizyty = wizytaDAO.getWizytyPacjenta(pacjent.getId());

        // Pobierz listę lekarzy do mapowania ID na dane
        LekarzDAO lekarzDAO = new LekarzDAO();
        List<Lekarz> lekarze = lekarzDAO.getAllLekarze();

        VBox visitsContainer = new VBox(10);
        visitsContainer.setPadding(new Insets(20));

        if (wizyty.isEmpty()) {
            Label noVisitsLabel = new Label("Brak wizyt dla tego pacjenta");
            noVisitsLabel.setFont(new Font("Segoe UI", 16));
            visitsContainer.getChildren().add(noVisitsLabel);
        } else {
            for (Wizyta wizyta : wizyty) {
                HBox visitBox = new HBox(10);
                visitBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 10;");
                visitBox.setAlignment(Pos.CENTER_LEFT);

                // Znajdź lekarza dla tej wizyty
                String lekarzInfo = lekarze.stream()
                        .filter(l -> l.getId() == wizyta.getIdLekarza())
                        .findFirst()
                        .map(l -> l.getImie() + " " + l.getNazwisko() + " (" + l.getSpecjalizacja() + ")")
                        .orElse("Nieznany lekarz");

                Label visitInfo = new Label(
                        "Data: " + wizyta.getDataWizyty().toLocalDate() + " " +
                                wizyta.getDataWizyty().toLocalTime() + "\n" +
                                "Lekarz: " + lekarzInfo
                );
                visitInfo.setFont(new Font("Segoe UI", 14));

                Button deleteBtn = new Button("Usuń");
                deleteBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");

                deleteBtn.setOnAction(e -> {
                    boolean success = wizytaDAO.usunWizyte(wizyta.getId());
                    if (success) {
                        pokazWizytyPacjenta(centerContent, pacjent); // Odśwież widok
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Nie udało się usunąć wizyty").showAndWait();
                    }
                });

                visitBox.getChildren().addAll(visitInfo, new Region(), deleteBtn);
                HBox.setHgrow(visitBox.getChildren().get(1), Priority.ALWAYS);
                visitsContainer.getChildren().add(visitBox);
            }
        }

        Button backBtn = new Button("Powrót");
        backBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        backBtn.setOnAction(e -> {
            patientsBtn.fire(); // Odśwież widok listy pacjentów
        });

        VBox mainContainer = new VBox(15, title, visitsContainer, backBtn);
        mainContainer.setPadding(new Insets(20));
        centerContent.getChildren().add(mainContainer);
    }

    public static void pokazFormularzEdycji(StackPane centerContent, Pacjent pacjent) {
        centerContent.getChildren().clear();

        Label formTitle = new Label("✏️ Edytuj pacjenta");
        formTitle.setFont(new Font("Segoe UI Semibold", 24));
        formTitle.setTextFill(Color.web("#2C3E50"));

        GridPane formGrid = new GridPane();
        formGrid.setHgap(20);
        formGrid.setVgap(15);
        formGrid.setPadding(new Insets(20));

        TextField imieField = new TextField(pacjent.getImie());
        stylPole(imieField);

        TextField nazwiskoField = new TextField(pacjent.getNazwisko());
        stylPole(nazwiskoField);

        TextField peselField = new TextField(pacjent.getPesel());
        stylPole(peselField);

        DatePicker dataPicker = new DatePicker(java.time.LocalDate.parse(pacjent.getDataUrodzenia()));
        dataPicker.setStyle("-fx-background-radius: 6;");

        TextField adresField = new TextField(pacjent.getAdres());
        stylPole(adresField);

        TextField telefonField = new TextField(pacjent.getTelefon());
        stylPole(telefonField);

        formGrid.add(new Label("Imię:"), 0, 0); formGrid.add(imieField, 1, 0);
        formGrid.add(new Label("Nazwisko:"), 0, 1); formGrid.add(nazwiskoField, 1, 1);
        formGrid.add(new Label("PESEL (11 cyfr):"), 0, 2); formGrid.add(peselField, 1, 2);
        formGrid.add(new Label("Data urodzenia:"), 0, 3); formGrid.add(dataPicker, 1, 3);
        formGrid.add(new Label("Adres:"), 0, 4); formGrid.add(adresField, 1, 4);
        formGrid.add(new Label("Telefon :"), 0, 5); formGrid.add(telefonField, 1, 5);

        Button saveBtn = new Button("💾 Zapisz zmiany");
        saveBtn.setFont(new Font("Segoe UI", 16));
        saveBtn.setStyle("""
                -fx-background-color: #2980B9;
                -fx-text-fill: white;
                -fx-padding: 10 20;
                -fx-background-radius: 8;
                -fx-cursor: hand;
        """);

        Label status = new Label();

        saveBtn.setOnAction(e -> {
            // Walidacja pól
            if (imieField.getText().isEmpty() || nazwiskoField.getText().isEmpty() || peselField.getText().isEmpty() ||
                    dataPicker.getValue() == null || adresField.getText().isEmpty() || telefonField.getText().isEmpty()) {
                status.setTextFill(Color.RED);
                status.setText("❌ Wszystkie pola muszą być wypełnione.");
            } else if (!imieField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                status.setTextFill(Color.RED);
                status.setText("❌ Pole Imię może zawierać tylko litery.");
            } else if (!nazwiskoField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                status.setTextFill(Color.RED);
                status.setText("❌ Pole Nazwisko może zawierać tylko litery.");
            } else {
                // Walidacja PESEL - musi mieć dokładnie 11 cyfr
            if (peselField.getText().trim().length() != 11 || !peselField.getText().trim().matches("\\d{11}")) {
                status.setTextFill(Color.RED);
                status.setText("❌ PESEL musi składać się z dokładnie 11 cyfr.");
                return;
            }
            
            // Walidacja numeru telefonu - musi mieć dokładnie 9 cyfr
            if (telefonField.getText().trim().length() != 9 || !telefonField.getText().trim().matches("\\d{9}")) {
                status.setTextFill(Color.RED);
                status.setText("❌ Numer telefonu musi składać się z dokładnie 9 cyfr.");
                return;
            }
            
            // Jeśli wszystkie pola są poprawnie wypełnione, zapisujemy zmiany
                pacjent.setImie(imieField.getText());
                pacjent.setNazwisko(nazwiskoField.getText());
                pacjent.setPesel(peselField.getText());
                pacjent.setDataUrodzenia(dataPicker.getValue().toString());
                pacjent.setAdres(adresField.getText());
                pacjent.setTelefon(telefonField.getText());

                PacjentDAO dao = new PacjentDAO();
                if (dao.czyPeselIstniejeUInnego(pacjent.getPesel(), pacjent.getId())) {
                    status.setTextFill(Color.RED);
                    status.setText("❌ Pacjent z podanym numerem PESEL już istnieje w bazie.");
                } else if (dao.edytujPacjenta(pacjent)) {
                    status.setTextFill(Color.GREEN);
                    status.setText("✅ Zapisano zmiany!");
                } else {
                    status.setTextFill(Color.RED);
                    status.setText("❌ Nie udało się zapisać zmian.");
                }
            }
        });

        VBox layout = new VBox(20, formTitle, formGrid, saveBtn, status);
        layout.setPadding(new Insets(40));
        centerContent.getChildren().add(layout);
    }

    public static void stylPole(TextField field) {
        field.setFont(new Font("Segoe UI", 14));
        field.setPrefWidth(250);
        field.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #bdc3c7;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 6 10;
        """);
    }

    public static Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        button.setFont(new Font("Segoe UI", 16));
        button.setStyle("""
                -fx-background-color: #2980B9;
                -fx-text-fill: white;
                -fx-background-radius: 8;
                -fx-cursor: hand;
        """);
        button.setOnMouseEntered(e -> button.setStyle("""
                -fx-background-color: #1F618D;
                -fx-text-fill: white;
                -fx-background-radius: 8;
                -fx-cursor: hand;
        """));
        button.setOnMouseExited(e -> button.setStyle("""
                -fx-background-color: #2980B9;
                -fx-text-fill: white;
                -fx-background-radius: 8;
                -fx-cursor: hand;
        """));
        return button;
    }

    // Nowa metoda do wyświetlania formularza edycji użytkownika
    public static void pokazFormularzEdycjiUzytkownika(StackPane centerContent, Uzytkownik uzytkownik, Button refreshBtn) {
        centerContent.getChildren().clear();

        Label formTitle = new Label("✏️ Edytuj użytkownika");
        formTitle.setFont(new Font("Segoe UI Semibold", 24));
        formTitle.setTextFill(Color.web("#2C3E50"));

        GridPane formGrid = new GridPane();
        formGrid.setHgap(20);
        formGrid.setVgap(15);
        formGrid.setPadding(new Insets(20));

        TextField imieField = new TextField(uzytkownik.getImie());
        stylPole(imieField);

        TextField nazwiskoField = new TextField(uzytkownik.getNazwisko());
        stylPole(nazwiskoField);

        TextField emailField = new TextField(uzytkownik.getEmail());
        stylPole(emailField);

        PasswordField hasloField = new PasswordField();
        hasloField.setPromptText("puste aby zostawić");
        stylPole(hasloField);

        Label rolaLabel = new Label(uzytkownik.getRola());
        rolaLabel.setFont(new Font("Segoe UI", 14));
        rolaLabel.setStyle("-fx-font-weight: bold;");

        formGrid.add(new Label("Imię:"), 0, 0); formGrid.add(imieField, 1, 0);
        formGrid.add(new Label("Nazwisko:"), 0, 1); formGrid.add(nazwiskoField, 1, 1);
        formGrid.add(new Label("Email:"), 0, 2); formGrid.add(emailField, 1, 2);
        formGrid.add(new Label("Nowe hasło:"), 0, 3); formGrid.add(hasloField, 1, 3);
        formGrid.add(new Label("Rola:"), 0, 4); formGrid.add(rolaLabel, 1, 4);

        Button saveBtn = new Button("💾 Zapisz zmiany");
        saveBtn.setFont(new Font("Segoe UI", 16));
        saveBtn.setStyle("""
                -fx-background-color: #2980B9;
                -fx-text-fill: white;
                -fx-padding: 10 20;
                -fx-background-radius: 8;
                -fx-cursor: hand;
        """);

        Button cancelBtn = new Button("🔙 Anuluj");
        cancelBtn.setFont(new Font("Segoe UI", 16));
        cancelBtn.setStyle("""
                -fx-background-color: #95a5a6;
                -fx-text-fill: white;
                -fx-padding: 10 20;
                -fx-background-radius: 8;
                -fx-cursor: hand;
        """);

        HBox buttonBox = new HBox(10, saveBtn, cancelBtn);

        Label status = new Label();

        saveBtn.setOnAction(e -> {
            // Walidacja pól
            if (imieField.getText().isEmpty() || nazwiskoField.getText().isEmpty() || emailField.getText().isEmpty()) {
                status.setTextFill(Color.RED);
                status.setText("❌ Imię, nazwisko i email nie mogą być puste.");
                return;
            }
            
            // Walidacja imienia - może zawierać tylko litery
            if (!imieField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                status.setTextFill(Color.RED);
                status.setText("❌ Pole Imię może zawierać tylko litery.");
                return;
            }
            
            // Walidacja nazwiska - może zawierać tylko litery
            if (!nazwiskoField.getText().matches("[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ\\s-]+")) {
                status.setTextFill(Color.RED);
                status.setText("❌ Pole Nazwisko może zawierać tylko litery.");
                return;
            }

            // Aktualizacja danych użytkownika
            uzytkownik.setImie(imieField.getText());
            uzytkownik.setNazwisko(nazwiskoField.getText());
            uzytkownik.setEmail(emailField.getText());

            // Warunek: jeśli hasło nie jest puste, zaktualizuj również hasło
            String noweHaslo = hasloField.getText();
            if (!noweHaslo.isEmpty()) {
                uzytkownik.setHaslo(noweHaslo);
            }

            // Zapisz zmiany w bazie danych
            UzytkownikDAO dao = new UzytkownikDAO();
            boolean success = dao.aktualizujUzytkownika(uzytkownik);

            if (success) {
                status.setTextFill(Color.GREEN);
                status.setText("✅ Zapisano zmiany!");
                
                // Dodajemy opóźnienie, żeby użytkownik zobaczył komunikat o sukcesie
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        Platform.runLater(() -> refreshBtn.fire()); // Odświeżenie widoku listy użytkowników
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();
            } else {
                status.setTextFill(Color.RED);
                status.setText("❌ Nie udało się zapisać zmian.");
            }
        });

        cancelBtn.setOnAction(e -> refreshBtn.fire());

        VBox layout = new VBox(20, formTitle, formGrid, buttonBox, status);
        layout.setPadding(new Insets(40));
        centerContent.getChildren().add(layout);
    }
}
