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

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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

        HBox topBar = new HBox(20, title, logoutBtn);
        topBar.setPadding(new Insets(20));
        topBar.setAlignment(Pos.CENTER_LEFT);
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

        wizytaTable = new TableView<>();
        wizytaTable.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7;");

        // Kolumna z datą
        TableColumn<Wizyta, String> dataCol = new TableColumn<>("Data");
        dataCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getDataWizyty().toLocalDate().toString()
        ));
        dataCol.setPrefWidth(150);

        // Kolumna z godziną
        TableColumn<Wizyta, String> godzinaCol = new TableColumn<>("Godzina");
        godzinaCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getDataWizyty().toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        ));
        godzinaCol.setPrefWidth(100);

        // Kolumna z pacjentem
        TableColumn<Wizyta, String> pacjentCol = new TableColumn<>("Pacjent");
        pacjentCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getPacjentImieNazwisko()
        ));
        pacjentCol.setPrefWidth(200);

        // Kolumna z notatkami
        TableColumn<Wizyta, String> notatkiCol = new TableColumn<>("Notatki");
        notatkiCol.setCellValueFactory(w -> new SimpleStringProperty(
                w.getValue().getNotatki() != null ? w.getValue().getNotatki() : ""
        ));

        wizytaTable.getColumns().addAll(dataCol, godzinaCol, pacjentCol, notatkiCol);

        // Przyciski
        Button refreshBtn = new Button("Odśwież");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshBtn.setOnAction(e -> loadWizyty());

        Button detailsBtn = new Button("Szczegóły");
        detailsBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        detailsBtn.setOnAction(e -> showWizytaDetails());

        HBox buttons = new HBox(10, refreshBtn, detailsBtn);
        buttons.setAlignment(Pos.CENTER);

        VBox vbox = new VBox(10, label, wizytaTable, buttons);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        return vbox;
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
        List<Wizyta> wizyty = dao.getWizytyDlaLekarzaWidok(idLekarza);
        wizytaTable.setItems(FXCollections.observableArrayList(wizyty));
    }

    private VBox createHarmonogramTab() {
        Label label = new Label("Harmonogram pracy");
        label.setFont(new Font("Segoe UI", 16));
        label.setStyle("-fx-text-fill: #2c3e50;");

        // Formularz dodawania nowego harmonogramu
        DatePicker datePicker = new DatePicker();
        datePicker.setPrefWidth(150);

        // Dodaj walidację dla przeszłych dat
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
        Label label = new Label("Lista pacjentów");
        label.setFont(new Font("Segoe UI", 16));

        TableView<String> table = new TableView<>();
        TableColumn<String, String> imieCol = new TableColumn<>("Imię");
        TableColumn<String, String> nazwiskoCol = new TableColumn<>("Nazwisko");
        TableColumn<String, String> peselCol = new TableColumn<>("PESEL");
        TableColumn<String, String> telefonCol = new TableColumn<>("Telefon");

        table.getColumns().addAll(imieCol, nazwiskoCol, peselCol, telefonCol);

        VBox vbox = new VBox(10, label, table);
        vbox.setPadding(new Insets(20));
        return vbox;
    }


}
