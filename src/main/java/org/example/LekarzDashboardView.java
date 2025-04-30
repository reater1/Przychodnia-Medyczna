package org.example;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.util.Objects;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.stage.Modality;
import java.util.stream.Collectors;
public class LekarzDashboardView {

    private int idLekarza;
    private TableView<Harmonogram> harmonogramTable;
    private TableView<Wizyta> wizytaTable;

    public void show(Stage primaryStage, String email, int idLekarza) {
        this.idLekarza = idLekarza;

        Label title = new Label("Panel Lekarza – " + email);
        title.setFont(new Font("Segoe UI Semibold", 22));
        title.setTextFill(Color.WHITE);

        Button logoutBtn = new Button("🚪 Wyloguj się");
        logoutBtn.setFont(new Font("Segoe UI", 14));
        logoutBtn.setStyle("""
                -fx-background-color: #e74c3c;
                -fx-text-fill: white;
                -fx-background-radius: 8;
        """);
        logoutBtn.setOnAction(e -> {
            primaryStage.setMaximized(false);
            LoginView.show(primaryStage);
        });

        BorderPane topBar = new BorderPane();
        topBar.setLeft(title);
        topBar.setRight(logoutBtn);
        topBar.setPadding(new Insets(20));
        topBar.setStyle("-fx-background-color: #2c3e50;");

        VBox sideMenu = new VBox(15);
        sideMenu.setPadding(new Insets(20));
        sideMenu.setStyle("-fx-background-color: #34495e;");
        sideMenu.setPrefWidth(200);

        Button wizytyBtn = new Button("📋 Wizyty");
        Button harmonogramBtn = new Button("📅 Harmonogram");
        Button pacjenciBtn = new Button("👤 Pacjenci");

        for (Button btn : new Button[]{wizytyBtn, harmonogramBtn, pacjenciBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setFont(new Font("Segoe UI", 16));
            btn.setStyle("-fx-background-color: #5dade2; -fx-text-fill: white;");
        }

        sideMenu.getChildren().addAll(wizytyBtn, harmonogramBtn, pacjenciBtn);

        StackPane contentArea = new StackPane();

        VBox wizytyPane = createWizytyTab();
        VBox harmonogramPane = createHarmonogramTab();
        VBox pacjenciPane = createPacjenciTab();

        contentArea.getChildren().addAll(wizytyPane, harmonogramPane, pacjenciPane);
        wizytyPane.setVisible(true);
        harmonogramPane.setVisible(false);
        pacjenciPane.setVisible(false);

        wizytyBtn.setOnAction(e -> {
            wizytyPane.setVisible(true);
            harmonogramPane.setVisible(false);
            pacjenciPane.setVisible(false);
            loadWizyty();
        });
        harmonogramBtn.setOnAction(e -> {
            wizytyPane.setVisible(false);
            harmonogramPane.setVisible(true);
            pacjenciPane.setVisible(false);
            loadHarmonogram();
        });
        pacjenciBtn.setOnAction(e -> {
            wizytyPane.setVisible(false);
            harmonogramPane.setVisible(false);
            pacjenciPane.setVisible(true);
        });

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(sideMenu);
        root.setCenter(contentArea);

        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.setTitle("Panel Lekarza");
        primaryStage.show();
        loadWizyty();
    }

    private VBox createWizytyTab() {
        Label label = new Label("Wizyty przypisane do Ciebie");
        label.setFont(new Font("Segoe UI", 16));
        label.setStyle("-fx-text-fill: #2c3e50;");

        DatePicker dateFilterPicker = new DatePicker();
        dateFilterPicker.setPrefWidth(150);

        Button filterButton = new Button("Filtruj");
        filterButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        filterButton.setOnAction(e -> filterWizytyByDate(dateFilterPicker.getValue()));

        Button showAllButton = new Button("Pokaż wszystkie");
        showAllButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        showAllButton.setOnAction(e -> loadWizyty());

        HBox filterBox = new HBox(10, new Label("Filtruj po dacie:"), dateFilterPicker, filterButton, showAllButton);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        wizytaTable = new TableView<>();
        wizytaTable.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7;");

        TableColumn<Wizyta, String> dataCol = new TableColumn<>("Data");
        dataCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getDataWizyty().toLocalDate().toString()
        ));
        dataCol.setPrefWidth(150);

        TableColumn<Wizyta, String> godzinaCol = new TableColumn<>("Godzina");
        godzinaCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getDataWizyty().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        godzinaCol.setPrefWidth(100);

        TableColumn<Wizyta, String> pacjentCol = new TableColumn<>("Pacjent");
        pacjentCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getPacjentImieNazwisko()
        ));
        pacjentCol.setPrefWidth(200);

        TableColumn<Wizyta, String> notatkiCol = new TableColumn<>("Notatki");
        notatkiCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getNotatki() != null ? w.getValue().getNotatki() : ""
        ));

        TableColumn<Wizyta, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(w -> {
            boolean ukonczona = w.getValue().getDataWizyty().isBefore(LocalDateTime.now());
            return new SimpleStringProperty(ukonczona ? "Ukończona" : "Zaplanowana");
        });
        statusCol.setPrefWidth(100);

        wizytaTable.getColumns().addAll(dataCol, godzinaCol, pacjentCol, statusCol, notatkiCol);

        Button refreshBtn = new Button("Odśwież");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshBtn.setOnAction(e -> loadWizyty());

        Button detailsBtn = new Button("Szczegóły");
        detailsBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        detailsBtn.setOnAction(e -> showWizytaDetails());

        Button addNoteBtn = new Button("Dodaj notatkę");
        addNoteBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        addNoteBtn.setOnAction(e -> addNoteToSelectedVisit());

        HBox buttons = new HBox(10, refreshBtn, detailsBtn, addNoteBtn);
        buttons.setAlignment(Pos.CENTER);

        VBox vbox = new VBox(10, label, filterBox, wizytaTable, buttons);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        return vbox;
    }
    private void addNoteToSelectedVisit() {
        Wizyta selected = wizytaTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Błąd", "Wybierz wizytę z listy", Alert.AlertType.WARNING);
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getNotatki() != null ? selected.getNotatki() : "");
        dialog.setTitle("Dodaj notatkę");
        dialog.setHeaderText("Wprowadź notatkę do wizyty");
        dialog.setContentText("Notatka:");

        dialog.showAndWait().ifPresent(note -> {
            WizytaDAO dao = new WizytaDAO();
            if (dao.zaktualizujNotatke(selected.getId(), note)) {
                selected.setNotatki(note);
                wizytaTable.refresh();
                showAlert("Sukces", "Notatka została zapisana", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Błąd", "Nie udało się zapisać notatki", Alert.AlertType.ERROR);
            }
        });
    }


    private void showWizytaDetails() {
        Wizyta selected = wizytaTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Błąd");
            alert.setHeaderText(null);
            alert.setContentText("Wybierz wizytę z listy");
            alert.showAndWait();
            return;
        }

        PacjentDAO pacjentDAO = new PacjentDAO();
        Pacjent pacjent = pacjentDAO.getPacjentById(selected.getIdPacjenta());

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Szczegóły wizyty");
        alert.setHeaderText("Informacje o wizycie");

        String content = "Pacjent: " + pacjent.getImie() + " " + pacjent.getNazwisko() + "\n" +
                "PESEL: " + pacjent.getPesel() + "\n" +
                "Telefon: " + pacjent.getTelefon() + "\n\n" +
                "Data wizyty: " + selected.getDataWizyty().toLocalDate() + "\n" +
                "Godzina: " + selected.getDataWizyty().toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));

        if (selected.getNotatki() != null && !selected.getNotatki().isEmpty()) {
            content += "\n\nNotatki:\n" + selected.getNotatki();
        }

        alert.setContentText(content);
        alert.showAndWait();
    }


    private void loadWizyty() {
        WizytaDAO dao = new WizytaDAO();
        List<Wizyta> wizyty = dao.getWizytyDlaLekarza(idLekarza);
        wizytaTable.setItems(FXCollections.observableArrayList(wizyty));
    }

    private void filterWizytyByDate(LocalDate date) {
        if (date != null) {
            WizytaDAO dao = new WizytaDAO();
            List<Wizyta> filteredWizyty = dao.getWizytyDlaLekarzaWgDaty(idLekarza, date);
            wizytaTable.setItems(FXCollections.observableArrayList(filteredWizyty));
        }
    }

    private VBox createHarmonogramTab() {
        Label label = new Label("Harmonogram pracy");
        label.setFont(new Font("Segoe UI", 16));
        label.setStyle("-fx-text-fill: #2c3e50;");

        // Formularz dodawania nowego harmonogramu
        DatePicker datePicker = new DatePicker();
        datePicker.setPrefWidth(150);

        //
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now())); // Ustawić przeszłe daty jako niedostępne
            }
        });

        Spinner<Integer> startHourSpinner = new Spinner<>(6, 22, 8);
        Spinner<Integer> startMinuteSpinner = new Spinner<>(0, 59, 0);
        Spinner<Integer> endHourSpinner = new Spinner<>(6, 22, 16);
        Spinner<Integer> endMinuteSpinner = new Spinner<>(0, 30, 0);

        startMinuteSpinner.setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(FXCollections.observableArrayList(0, 30)));
        endMinuteSpinner.setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(FXCollections.observableArrayList(0, 30)));

        HBox hoursBox = new HBox(5,
                startHourSpinner, new Label(":"), startMinuteSpinner,
                new Label(" - "),
                endHourSpinner, new Label(":"), endMinuteSpinner
        );
        hoursBox.setAlignment(Pos.CENTER);

        Button addButton = new Button("Dodaj dzień pracy");
        addButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        addButton.setOnAction(e -> {
            LocalDate date = datePicker.getValue();
            if (date != null) {
                LocalTime startTime = LocalTime.of(startHourSpinner.getValue(), startMinuteSpinner.getValue());
                LocalTime endTime = LocalTime.of(endHourSpinner.getValue(), endMinuteSpinner.getValue());

                if (endTime.isAfter(startTime)) {
                    HarmonogramDAO dao = new HarmonogramDAO();
                    if (dao.dodajHarmonogram(idLekarza, date, startTime, endTime)) {
                        loadHarmonogram();
                        showAlert("Sukces", "Dodano dzień pracy do harmonogramu", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Błąd", "Nie udało się dodać dnia pracy", Alert.AlertType.ERROR);
                    }
                } else {
                    showAlert("Błąd", "Godzina końca musi być późniejsza niż godzina startu", Alert.AlertType.ERROR);
                }
            } else {
                showAlert("Błąd", "Wybierz datę", Alert.AlertType.ERROR);
            }
        });

        Button removeButton = new Button("Usuń wybrany dzień");
        removeButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        removeButton.setOnAction(e -> {
            Harmonogram selected = harmonogramTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                HarmonogramDAO dao = new HarmonogramDAO();
                if (dao.usunHarmonogram(idLekarza, selected.getData())) {
                    loadHarmonogram();
                    showAlert("Sukces", "Usunięto dzień pracy z harmonogramu", Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Błąd", "Nie udało się usunąć dnia pracy", Alert.AlertType.ERROR);
                }
            } else {
                showAlert("Błąd", "Wybierz dzień do usunięcia", Alert.AlertType.ERROR);
            }
        });

        // Tabela z harmonogramem
        harmonogramTable = new TableView<>();
        harmonogramTable.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7;");

        TableColumn<Harmonogram, String> dataCol = new TableColumn<>("Data");
        dataCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getData().toString()));
        dataCol.setPrefWidth(150);

        TableColumn<Harmonogram, String> startCol = new TableColumn<>("Godzina startu");
        startCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getGodzinaStart().format(DateTimeFormatter.ofPattern("HH:mm"))));
        startCol.setPrefWidth(120);

        TableColumn<Harmonogram, String> endCol = new TableColumn<>("Godzina końca");
        endCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getGodzinaKoniec().format(DateTimeFormatter.ofPattern("HH:mm"))));
        endCol.setPrefWidth(120);

        harmonogramTable.getColumns().addAll(dataCol, startCol, endCol);

        // Przyciski zarządzania
        HBox formBox = new HBox(10,
                new Label("Data:"), datePicker,
                new Label("Godziny pracy:"), hoursBox,
                addButton, removeButton
        );
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.setPadding(new Insets(10));

        VBox vbox = new VBox(10, label, formBox, harmonogramTable);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        return vbox;
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void loadHarmonogram() {
        HarmonogramDAO dao = new HarmonogramDAO();
        List<Harmonogram> harmonogramList = dao.getHarmonogramLekarza(idLekarza);
        harmonogramTable.setItems(FXCollections.observableArrayList(harmonogramList));
    }




    private VBox createPacjenciTab() {
        Label label = new Label("Twoi pacjenci");
        label.setFont(new Font("Segoe UI", 16));
        label.setStyle("-fx-text-fill: #2c3e50;");

        TextField searchField = new TextField();
        searchField.setPromptText("Wyszukaj pacjenta po imieniu, nazwisku, PESEL, adresie...");
        searchField.setPrefWidth(300);

        VBox listContainer = new VBox(10);
        listContainer.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(listContainer);
        scrollPane.setFitToWidth(true);

        VBox mainContainer = new VBox(10, label, searchField, scrollPane);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setStyle("-fx-background-color: #ecf0f1;");

        loadPacjenciUI(searchField, listContainer);

        return mainContainer;
    }

    private void loadPacjenciUI(TextField searchField, VBox listContainer) {
        WizytaDAO wizytaDAO = new WizytaDAO();
        PacjentDAO pacjentDAO = new PacjentDAO();

        List<Wizyta> wizyty = wizytaDAO.getWizytyDlaLekarza(idLekarza);
        List<Integer> pacjentIds = wizyty.stream()
                .map(Wizyta::getIdPacjenta)
                .distinct()
                .collect(Collectors.toList());

        List<Pacjent> pacjenci = pacjentIds.stream()
                .map(pacjentDAO::getPacjentById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Runnable refreshList = () -> {
            String[] queryParts = searchField.getText().toLowerCase().split("\\s+");
            listContainer.getChildren().clear();

            for (Pacjent pacjent : pacjenci) {
                boolean matches = true;
                for (String part : queryParts) {
                    if (!part.isEmpty()) {
                        matches &= pacjent.getImie().toLowerCase().contains(part)
                                || pacjent.getNazwisko().toLowerCase().contains(part)
                                || pacjent.getPesel().contains(part)
                                || pacjent.getAdres().toLowerCase().contains(part);
                    }
                }
                if (!matches) continue;

                VBox pacjentBox = new VBox(5);
                pacjentBox.setStyle("""
                -fx-border-color: #ccc;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                -fx-padding: 10;
                -fx-background-color: white;
            """);

                Label infoLabel = new Label(
                        "Imię: " + pacjent.getImie() + "\n" +
                                "Nazwisko: " + pacjent.getNazwisko() + "\n" +
                                "PESEL: " + pacjent.getPesel() + "\n" +
                                "Data urodzenia: " + pacjent.getDataUrodzenia() + "\n" +
                                "Adres: " + pacjent.getAdres() + "\n" +
                                "Telefon: " + pacjent.getTelefon()
                );
                infoLabel.setFont(new Font("Segoe UI", 14));

                Button pokazWizytyBtn = new Button("Pokaż wizyty");
                pokazWizytyBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");
                pokazWizytyBtn.setOnAction(e -> {
                    pokazWizytyPacjenta(listContainer, pacjent);
                });

                pacjentBox.getChildren().addAll(infoLabel, pokazWizytyBtn);
                listContainer.getChildren().add(pacjentBox);
            }
        };

        searchField.textProperty().addListener((obs, oldVal, newVal) -> refreshList.run());
        refreshList.run();
    }

    private void pokazWizytyPacjenta(VBox container, Pacjent pacjent) {
        // Zapisujemy oryginalną zawartość kontenera przed zmianami
        VBox originalContainer = new VBox();
        originalContainer.getChildren().addAll(container.getChildren());

        // Czyścimy kontener
        container.getChildren().clear();

        Label title = new Label("📅 Wizyty pacjenta: " + pacjent.getImie() + " " + pacjent.getNazwisko());
        title.setFont(new Font("Segoe UI Semibold", 24));
        title.setTextFill(Color.web("#2C3E50"));

        WizytaDAO wizytaDAO = new WizytaDAO();
        List<Wizyta> wizyty = wizytaDAO.getWizytyPacjenta(pacjent.getId()).stream()
                .filter(w -> w.getIdLekarza() == idLekarza)
                .collect(Collectors.toList());

        VBox visitsContainer = new VBox(10);
        visitsContainer.setPadding(new Insets(20));

        if (wizyty.isEmpty()) {
            Label noVisitsLabel = new Label("Brak wizyt dla tego pacjenta");
            noVisitsLabel.setFont(new Font("Segoe UI", 16));
            visitsContainer.getChildren().add(noVisitsLabel);
        } else {
            for (Wizyta wizyta : wizyty) {
                VBox visitBox = new VBox(5);
                visitBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 10; -fx-background-color: #f9f9f9;");

                Label visitInfo = new Label(
                        "Data: " + wizyta.getDataWizyty().toLocalDate() + " " +
                                wizyta.getDataWizyty().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")) + "\n" +
                                "Status: " + (wizyta.getDataWizyty().isBefore(LocalDateTime.now()) ? "Ukończona" : "Zaplanowana")
                );
                visitInfo.setFont(new Font("Segoe UI", 14));

                // Dodajemy notatki jeśli istnieją
                if (wizyta.getNotatki() != null && !wizyta.getNotatki().isEmpty()) {
                    Label notesLabel = new Label("Notatki: " + wizyta.getNotatki());
                    notesLabel.setFont(new Font("Segoe UI", 14));
                    notesLabel.setStyle("-fx-text-fill: #555; -fx-font-style: italic;");
                    notesLabel.setWrapText(true);
                    visitBox.getChildren().add(notesLabel);
                }

                HBox buttonBox = new HBox();
                buttonBox.setAlignment(Pos.CENTER_RIGHT);

                Button addNoteBtn = new Button("Edytuj notatkę");
                addNoteBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                addNoteBtn.setOnAction(e -> {
                    TextInputDialog dialog = new TextInputDialog(wizyta.getNotatki() != null ? wizyta.getNotatki() : "");
                    dialog.setTitle("Edytuj notatkę");
                    dialog.setHeaderText("Wprowadź notatkę do wizyty");
                    dialog.setContentText("Notatka:");

                    dialog.showAndWait().ifPresent(note -> {
                        WizytaDAO dao = new WizytaDAO();
                        if (dao.zaktualizujNotatke(wizyta.getId(), note)) {
                            wizyta.setNotatki(note);
                            // Odśwież widok
                            pokazWizytyPacjenta(container, pacjent);
                            showAlert("Sukces", "Notatka została zapisana", Alert.AlertType.INFORMATION);
                        } else {
                            showAlert("Błąd", "Nie udało się zapisać notatki", Alert.AlertType.ERROR);
                        }
                    });
                });

                buttonBox.getChildren().add(addNoteBtn);
                visitBox.getChildren().addAll(visitInfo, buttonBox);
                visitsContainer.getChildren().add(visitBox);
            }
        }

        Button backBtn = new Button("← Powrót do listy pacjentów");
        backBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        backBtn.setOnAction(e -> {
            // Przywracamy oryginalną zawartość kontenera
            container.getChildren().setAll(originalContainer.getChildren());
        });

        VBox mainContainer = new VBox(15, title, visitsContainer, backBtn);
        mainContainer.setPadding(new Insets(20));
        container.getChildren().add(mainContainer);
    }





}
