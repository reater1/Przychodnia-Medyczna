package org.example;

import com.itextpdf.text.pdf.BaseFont;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;
import javafx.util.Pair;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.IntStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.stage.Modality;
import java.util.stream.Collectors;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.transformation.FilteredList;



// Helper class for storing three values
class Triple<K, V, T> {
    private final K key;
    private final V value;
    private final T third;

    public Triple(K key, V value, T third) {
        this.key = key;
        this.value = value;
        this.third = third;
    }

    public K getKey() { return key; }
    public V getValue() { return value; }
    public T getThird() { return third; }
}

public class LekarzDashboardView {

    private int idLekarza;
    private TableView<Harmonogram> harmonogramTable;
    private TableView<Wizyta> wizytaTable;
    private Button pacjenciBtn;
    private VBox listContainer;
    private TextField searchField;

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
        pacjenciBtn = new Button("👤 Pacjenci");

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

        // Dodaj obsługę dwukrotnego kliknięcia
        wizytaTable.setRowFactory(tv -> {
            TableRow<Wizyta> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Wizyta wizyta = row.getItem();
                    przejdzDoPacjentaZPacjentem(wizyta.getIdPacjenta());
                }
            });
            return row;
        });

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

        TableColumn<Wizyta, String> skierowanieCol = new TableColumn<>("Skierowanie");
        skierowanieCol.setCellValueFactory(w -> {
            boolean maSkierowanie = czyMaSkierowanie(w.getValue());
            return new SimpleStringProperty(maSkierowanie ? "Wystawione" : "Brak");
        });
        skierowanieCol.setPrefWidth(80);

        TableColumn<Wizyta, String> receptaCol = new TableColumn<>("Recepta");
        receptaCol.setCellValueFactory(w -> {
            boolean maRecepte = czyMaRecepte(w.getValue());
            return new SimpleStringProperty(maRecepte ? "Wystawione" : "Brak");
        });
        receptaCol.setPrefWidth(80);

        wizytaTable.getColumns().addAll(dataCol, godzinaCol, pacjentCol, statusCol, notatkiCol, skierowanieCol, receptaCol);

        Button refreshBtn = new Button("Odśwież");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshBtn.setOnAction(e -> loadWizyty());

        Button detailsBtn = new Button("Szczegóły");
        detailsBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        detailsBtn.setOnAction(e -> showWizytaDetails());

        Button addNoteBtn = new Button("Dodaj notatkę");
        addNoteBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        addNoteBtn.setOnAction(e -> addNoteToSelectedVisit());

        Button addSkierowanieBtn = new Button("Dodaj skierowanie");
        addSkierowanieBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");
        addSkierowanieBtn.setOnAction(e -> dodajSkierowanie());

        Button przegladajSkierowaniaBtn = new Button("Przeglądaj skierowania");
        przegladajSkierowaniaBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white;");
        przegladajSkierowaniaBtn.setOnAction(e -> przegladajSkierowania());

        Button addReceptaBtn = new Button("Dodaj receptę");
        addReceptaBtn.setStyle("-fx-background-color: #16a085; -fx-text-fill: white;");
        addReceptaBtn.setOnAction(e -> dodajRecepte());

        Button przegladajReceptyBtn = new Button("Przeglądaj recepty");
        przegladajReceptyBtn.setStyle("-fx-background-color: #1abc9c; -fx-text-fill: white;");
        przegladajReceptyBtn.setOnAction(e -> przegladajRecepty());

        HBox buttons = new HBox(10, refreshBtn, detailsBtn, addNoteBtn, addSkierowanieBtn, przegladajSkierowaniaBtn, addReceptaBtn, przegladajReceptyBtn);
        buttons.setAlignment(Pos.CENTER);

        VBox vbox = new VBox(10, label, filterBox, wizytaTable, buttons);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        return vbox;
    }

    private void przejdzDoPacjentaZPacjentem(int idPacjenta) {
        pacjenciBtn.fire();

        PacjentDAO pacjentDAO = new PacjentDAO();
        Pacjent pacjent = pacjentDAO.getPacjentById(idPacjenta);

        if (pacjent != null) {
            Platform.runLater(() -> {
                listContainer.getChildren().clear();
                pokazWizytyPacjenta(listContainer, pacjent);
            });
        } else {
            showAlert("Błąd", "Nie znaleziono pacjenta", Alert.AlertType.ERROR);
        }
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

        // Zakres dat
        HBox dateRangeBox = new HBox(10);
        dateRangeBox.setAlignment(Pos.CENTER_LEFT);

        Label fromLabel = new Label("Od:");
        DatePicker fromDatePicker = new DatePicker();
        fromDatePicker.setPrefWidth(150);

        Label toLabel = new Label("Do:");
        DatePicker toDatePicker = new DatePicker();
        toDatePicker.setPrefWidth(150);

        CheckBox multiDateCheckBox = new CheckBox("Wiele dni");
        multiDateCheckBox.setSelected(false);

        // Ukryj wybór zakresu dat do momentu zaznaczenia checkbox'a
        toLabel.setVisible(false);
        toDatePicker.setVisible(false);

        multiDateCheckBox.setOnAction(e -> {
            boolean isMultiDate = multiDateCheckBox.isSelected();
            toLabel.setVisible(isMultiDate);
            toDatePicker.setVisible(isMultiDate);
        });

        dateRangeBox.getChildren().addAll(fromLabel, fromDatePicker, multiDateCheckBox, toLabel, toDatePicker);

        // Ustawienie walidacji dat
        fromDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
            }
        });

        toDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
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

        Button addButton = new Button("Dodaj do harmonogramu");
        addButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        addButton.setOnAction(e -> {
            LocalDate fromDate = fromDatePicker.getValue();

            if (fromDate == null) {
                showAlert("Błąd", "Wybierz datę początkową", Alert.AlertType.ERROR);
                return;
            }

            LocalTime startTime = LocalTime.of(startHourSpinner.getValue(), startMinuteSpinner.getValue());
            LocalTime endTime = LocalTime.of(endHourSpinner.getValue(), endMinuteSpinner.getValue());

            if (!endTime.isAfter(startTime)) {
                showAlert("Błąd", "Godzina końca musi być późniejsza niż godzina startu", Alert.AlertType.ERROR);
                return;
            }

            if (multiDateCheckBox.isSelected()) {
                LocalDate toDate = toDatePicker.getValue();

                if (toDate == null) {
                    showAlert("Błąd", "Wybierz datę końcową", Alert.AlertType.ERROR);
                    return;
                }

                if (toDate.isBefore(fromDate)) {
                    showAlert("Błąd", "Data końcowa nie może być wcześniejsza niż początkowa", Alert.AlertType.ERROR);
                    return;
                }

                // Dodaj harmonogram dla zakresu dat
                dodajHarmonogramDlaZakresuDat(fromDate, toDate, startTime, endTime);
            } else {
                // Dodaj harmonogram dla pojedynczego dnia
                HarmonogramDAO dao = new HarmonogramDAO();
                if (dao.dodajHarmonogram(idLekarza, fromDate, startTime, endTime)) {
                    loadHarmonogram();
                    showAlert("Sukces", "Dodano dzień pracy do harmonogramu", Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Błąd", "Nie udało się dodać dnia pracy", Alert.AlertType.ERROR);
                }
            }
        });

        Button removeButton = new Button("Usuń wybrany dzień");
        removeButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        removeButton.setOnAction(e -> {
            Harmonogram selected = harmonogramTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                // Sprawdzanie, czy data jest w ciągu 14 dni od dziś
                LocalDate today = LocalDate.now();
                LocalDate limitDate = today.plusDays(14);

                if (selected.getData().isBefore(limitDate) && !selected.getData().isBefore(today)) {
                    showAlert("Ograniczenie",
                            "Nie można usunąć dnia pracy w ciągu najbliższych 14 dni.\nPacjenci mogą mieć już zaplanowane wizyty w tym terminie.",
                            Alert.AlertType.WARNING);
                    return;
                }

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

        VBox formBox = new VBox(10);
        formBox.getChildren().addAll(
                dateRangeBox,
                new HBox(10, new Label("Godziny pracy:"), hoursBox)
        );
        formBox.setPadding(new Insets(10));

        HBox buttonsBox = new HBox(10, addButton, removeButton);
        buttonsBox.setAlignment(Pos.CENTER);

        VBox vbox = new VBox(10, label, formBox, buttonsBox, harmonogramTable);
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

    private void dodajHarmonogramDlaZakresuDat(LocalDate dataOd, LocalDate dataDo, LocalTime godzinaStart, LocalTime godzinaKoniec) {
        HarmonogramDAO dao = new HarmonogramDAO();
        int licznikDni = 0;
        int licznikBledow = 0;

        // Tworzymy listę dat od dataOd do dataDo
        List<LocalDate> daty = new ArrayList<>();
        LocalDate currentDate = dataOd;
        while (!currentDate.isAfter(dataDo)) {
            daty.add(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        // Dialog potwierdzający
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Potwierdzenie");
        confirmDialog.setHeaderText("Dodawanie harmonogramu dla wielu dni");
        confirmDialog.setContentText("Czy na pewno chcesz dodać harmonogram dla " + daty.size() + " dni?");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Progress bar dialog
            Stage progressStage = new Stage();
            progressStage.initModality(Modality.APPLICATION_MODAL);
            progressStage.setTitle("Dodawanie harmonogramu");
            progressStage.setResizable(false);

            ProgressBar progressBar = new ProgressBar(0);
            progressBar.setPrefWidth(300);

            Label statusLabel = new Label("Przetwarzanie...");

            VBox progressBox = new VBox(10, statusLabel, progressBar);
            progressBox.setPadding(new Insets(20));
            progressBox.setAlignment(Pos.CENTER);

            Scene progressScene = new Scene(progressBox);
            progressStage.setScene(progressScene);
            progressStage.show();

            // Wykonaj dodawanie w osobnym wątku
            Thread thread = new Thread(() -> {
                int totalDays = daty.size();
                final int[] processed = {0};
                final int[] successful = {0};
                final int[] failed = {0};

                for (LocalDate data : daty) {
                    try {
                        boolean success = dao.dodajHarmonogram(idLekarza, data, godzinaStart, godzinaKoniec);

                        if (success) {
                            successful[0]++;
                        } else {
                            failed[0]++;
                        }
                    } catch (Exception ex) {
                        failed[0]++;
                    }

                    processed[0]++;
                    double progress = (double) processed[0] / totalDays;

                    Platform.runLater(() -> {
                        progressBar.setProgress(progress);
                        statusLabel.setText("Przetworzono " + processed[0] + " z " + totalDays + " dni");
                    });
                }

                Platform.runLater(() -> {
                    progressStage.close();

                    // Pokaż podsumowanie
                    Alert summary = new Alert(Alert.AlertType.INFORMATION);
                    summary.setTitle("Podsumowanie operacji");
                    summary.setHeaderText("Dodawanie harmonogramu zakończone");
                    summary.setContentText("Pomyślnie dodano: " + successful[0] + " dni\n" +
                            "Błędy: " + failed[0] + " dni");
                    summary.showAndWait();

                    // Odśwież tabelę harmonogramów
                    loadHarmonogram();
                });
            });

            thread.start();
        }
    }

    private VBox createPacjenciTab() {
        Label label = new Label("Twoi pacjenci");
        label.setFont(new Font("Segoe UI", 16));
        label.setStyle("-fx-text-fill: #2c3e50;");

        searchField = new TextField();
        searchField.setPromptText("Wyszukaj pacjenta po imieniu, nazwisku, PESEL, adresie...");
        searchField.setPrefWidth(300);

        listContainer = new VBox(10);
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
        VBox originalContainer = new VBox();
        originalContainer.getChildren().addAll(container.getChildren());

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

                if (wizyta.getNotatki() != null && !wizyta.getNotatki().isEmpty()) {
                    Label notesLabel = new Label("Notatki: " + wizyta.getNotatki());
                    notesLabel.setFont(new Font("Segoe UI", 14));
                    notesLabel.setStyle("-fx-text-fill: #555; -fx-font-style: italic;");
                    notesLabel.setWrapText(true);
                    visitBox.getChildren().add(notesLabel);
                }

                HBox buttonBox = new HBox(10);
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
                            pokazWizytyPacjenta(container, pacjent);
                            showAlert("Sukces", "Notatka została zapisana", Alert.AlertType.INFORMATION);
                        } else {
                            showAlert("Błąd", "Nie udało się zapisać notatki", Alert.AlertType.ERROR);
                        }
                    });
                });

                if (czyMaSkierowanie(wizyta)) {
                    Button openReferralBtn = new Button("Otwórz skierowanie");
                    openReferralBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white;");
                    openReferralBtn.setOnAction(e -> otworzSkierowanieDlaWizyty(wizyta));
                    buttonBox.getChildren().add(openReferralBtn);
                }

                if (czyMaRecepte(wizyta)) {
                    Button openReceptaBtn = new Button("Otwórz receptę");
                    openReceptaBtn.setStyle("-fx-background-color: #16a085; -fx-text-fill: white;");
                    openReceptaBtn.setOnAction(e -> otworzRecepteDlaWizyty(wizyta));
                    buttonBox.getChildren().add(openReceptaBtn);
                }

                buttonBox.getChildren().add(addNoteBtn);
                visitBox.getChildren().addAll(visitInfo, buttonBox);
                visitsContainer.getChildren().add(visitBox);
            }
        }

        Button backBtn = new Button("← Powrót do listy pacjentów");
        backBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        backBtn.setOnAction(e -> {
            container.getChildren().setAll(originalContainer.getChildren());
        });

        VBox mainContainer = new VBox(15, title, visitsContainer, backBtn);
        mainContainer.setPadding(new Insets(20));
        container.getChildren().add(mainContainer);
    }

    private void otworzSkierowanieDlaWizyty(Wizyta wizyta) {
        try {
            PacjentDAO pacjentDAO = new PacjentDAO();
            Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

            String safeNazwisko = pacjent.getNazwisko().replace(" ", "_")
                    .replace("ł", "l").replace("Ł", "L")
                    .replace("ż", "z").replace("Ż", "Z")
                    .replace("ź", "z").replace("Ź", "Z")
                    .replace("ć", "c").replace("Ć", "C")
                    .replace("ę", "e").replace("Ę", "E")
                    .replace("ś", "s").replace("Ś", "S")
                    .replace("ą", "a").replace("Ą", "A")
                    .replace("ń", "n").replace("Ń", "N")
                    .replace("ó", "o").replace("Ó", "O");

            String fileName = "src/skierowaniaPDF/Skierowanie_" + safeNazwisko + "_"
                    + wizyta.getDataWizyty().toLocalDate() + ".pdf";

            File file = new File(fileName);

            if (file.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    showAlert("Błąd", "Nie można otworzyć pliku na tym systemie", Alert.AlertType.ERROR);
                }
            } else {
                showAlert("Błąd", "Plik skierowania nie istnieje:\n" + file.getAbsolutePath(), Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Błąd", "Nie udało się otworzyć skierowania: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void otworzRecepteDlaWizyty(Wizyta wizyta) {
        try {
            PacjentDAO pacjentDAO = new PacjentDAO();
            Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

            String safeNazwisko = pacjent.getNazwisko().replace(" ", "_")
                    .replace("ł", "l").replace("Ł", "L")
                    .replace("ż", "z").replace("Ż", "Z")
                    .replace("ź", "z").replace("Ź", "Z")
                    .replace("ć", "c").replace("Ć", "C")
                    .replace("ę", "e").replace("Ę", "E")
                    .replace("ś", "s").replace("Ś", "S")
                    .replace("ą", "a").replace("Ą", "A")
                    .replace("ń", "n").replace("Ń", "N")
                    .replace("ó", "o").replace("Ó", "O");

            String fileName = "src/receptyPDF/Recepta_" + safeNazwisko + "_"
                    + wizyta.getDataWizyty().toLocalDate() + ".pdf";

            File file = new File(fileName);

            if (file.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    showAlert("Błąd", "Nie można otworzyć pliku na tym systemie", Alert.AlertType.ERROR);
                }
            } else {
                showAlert("Błąd", "Plik recepty nie istnieje:\n" + file.getAbsolutePath(), Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Błąd", "Nie udało się otworzyć recepty: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void dodajSkierowanie() {
        Wizyta selected = wizytaTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Błąd", "Wybierz wizytę z listy", Alert.AlertType.WARNING);
            return;
        }

        if (selected.getDataWizyty().isAfter(LocalDateTime.now())) {
            showAlert("Błąd", "Nie można wystawić skierowania przed wizytą", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Wystaw skierowanie");
        dialog.setHeaderText("Wprowadź rozpoznanie i treść skierowania");

        ButtonType confirmButtonType = new ButtonType("Potwierdź", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField rozpoznanieField = new TextField();
        rozpoznanieField.setPromptText("Rozpoznanie");
        TextArea opisArea = new TextArea();
        opisArea.setPromptText("Treść skierowania");
        opisArea.setPrefRowCount(3);

        grid.add(new Label("Rozpoznanie:"), 0, 0);
        grid.add(rozpoznanieField, 1, 0);
        grid.add(new Label("Treść skierowania:"), 0, 1);
        grid.add(opisArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                return new Pair<>(rozpoznanieField.getText(), opisArea.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            SkierowanieDAO skierowanieDAO = new SkierowanieDAO();
            if (skierowanieDAO.dodajSkierowanie(selected.getId(), result.getKey(), result.getValue())) {
                generujPDFSkierowania(selected, result.getKey(), result.getValue());
                showAlert("Sukces", "Skierowanie zostało wystawione i zapisane", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Błąd", "Nie udało się zapisać skierowania", Alert.AlertType.ERROR);
            }
        });
    }

    private void dodajRecepte() {
        Wizyta selected = wizytaTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Błąd", "Wybierz wizytę z listy", Alert.AlertType.WARNING);
            return;
        }

        if (selected.getDataWizyty().isAfter(LocalDateTime.now())) {
            showAlert("Błąd", "Nie można wystawić recepty przed wizytą", Alert.AlertType.WARNING);
            return;
        }

        // Tworzymy okno dialogowe z możliwością dodawania wielu leków
        Dialog<Pair<List<Triple<String, String, String>>, String>> dialog = new Dialog<>();
        dialog.setTitle("Wystaw receptę");
        dialog.setHeaderText("Wprowadź dane recepty");

        ButtonType confirmButtonType = new ButtonType("Potwierdź", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        // Główny kontener
        VBox mainContainer = new VBox(10);
        mainContainer.setPadding(new Insets(20, 10, 10, 10));

        // Lista trojek lek-dawkowanie-odplatnosc
        List<Triple<TextField, TextField, TextField>> lekiDawkowanieOdplatnoscFields = new ArrayList<>();
        VBox lekiContainer = new VBox(10);
        lekiContainer.setPadding(new Insets(0, 0, 10, 0));

        // Funkcja dodająca nowe pole dla leku, dawkowania i odpłatności
        Runnable dodajPoleLeków = () -> {
            HBox lekRow = new HBox(10);
            TextField lekField = new TextField();
            lekField.setPromptText("Nazwa leku");
            lekField.setPrefWidth(150);

            TextField dawkowanieField = new TextField();
            dawkowanieField.setPromptText("Dawkowanie");
            dawkowanieField.setPrefWidth(200);

            TextField odplatnoscField = new TextField();
            odplatnoscField.setPromptText("Odpłatność");
            odplatnoscField.setPrefWidth(100);

            Button usunBtn = new Button("Usuń");
            usunBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            usunBtn.setOnAction(e -> {
                lekiContainer.getChildren().remove(lekRow);
                lekiDawkowanieOdplatnoscFields.remove(new Triple<>(lekField, dawkowanieField, odplatnoscField));
            });

            lekRow.getChildren().addAll(lekField, dawkowanieField, odplatnoscField, usunBtn);
            lekiContainer.getChildren().add(lekRow);
            lekiDawkowanieOdplatnoscFields.add(new Triple<>(lekField, dawkowanieField, odplatnoscField));
        };

        // Dodajmy pierwsze pole na start
        dodajPoleLeków.run();

        Button dodajLekBtn = new Button("+ Dodaj kolejny lek");
        dodajLekBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        dodajLekBtn.setOnAction(e -> dodajPoleLeków.run());

        ScrollPane scrollPane = new ScrollPane(lekiContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(200);

        // Pole na uwagi
        Label uwagiLabel = new Label("Uwagi:");
        TextArea uwagiArea = new TextArea();
        uwagiArea.setPromptText("Uwagi");
        uwagiArea.setPrefRowCount(3);

        mainContainer.getChildren().addAll(
                new Label("Leki i dawkowanie:"),
                scrollPane,
                dodajLekBtn,
                uwagiLabel,
                uwagiArea
        );

        dialog.getDialogPane().setContent(mainContainer);
        dialog.getDialogPane().setPrefWidth(600);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                List<Triple<String, String, String>> lekiDawkowanieOdplatnosc = new ArrayList<>();
                for (Triple<TextField, TextField, TextField> triple : lekiDawkowanieOdplatnoscFields) {
                    String lek = triple.getKey().getText().trim();
                    String dawkowanie = triple.getValue().getText().trim();
                    String odplatnosc = triple.getThird().getText().trim();
                    if (!lek.isEmpty()) {
                        lekiDawkowanieOdplatnosc.add(new Triple<>(lek, dawkowanie, odplatnosc));
                    }
                }
                return new Pair<>(lekiDawkowanieOdplatnosc, uwagiArea.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            List<Triple<String, String, String>> lekiDawkowanieOdplatnosc = result.getKey();
            String uwagi = result.getValue();

            if (lekiDawkowanieOdplatnosc.isEmpty()) {
                showAlert("Błąd", "Musisz dodać przynajmniej jeden lek", Alert.AlertType.ERROR);
                return;
            }

            // Konwertujemy listę leków, dawkowań i odpłatności do formatu tekstowego do zapisania w bazie
            StringBuilder lekiSB = new StringBuilder();
            StringBuilder dawkowanieSB = new StringBuilder();
            StringBuilder odplatnoscSB = new StringBuilder();

            for (Triple<String, String, String> triple : lekiDawkowanieOdplatnosc) {
                if (lekiSB.length() > 0) {
                    lekiSB.append(", ");
                    dawkowanieSB.append(", ");
                    odplatnoscSB.append(", ");
                }
                lekiSB.append(triple.getKey());
                dawkowanieSB.append(triple.getValue());
                odplatnoscSB.append(triple.getThird());
            }

            ReceptaDAO receptaDAO = new ReceptaDAO();
            if (receptaDAO.dodajRecepte(selected.getId(), lekiSB.toString(), dawkowanieSB.toString(), odplatnoscSB.toString(), uwagi)) {
                generujPDFRecepty(selected, lekiDawkowanieOdplatnosc, uwagi);
                showAlert("Sukces", "Recepta została wystawiona i zapisana", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Błąd", "Nie udało się zapisać recepty", Alert.AlertType.ERROR);
            }
        });
    }

    private void generujPDFSkierowania(Wizyta wizyta, String rozpoznanie, String trescSkierowania) {
        try {
            new File("src/skierowaniaPDF").mkdirs();

            String fontPath = "c:/windows/fonts/arial.ttf";
            BaseFont baseFont = BaseFont.createFont(
                    fontPath,
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED
            );

            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(baseFont, 12);
            com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(baseFont, 12, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontHeader = new com.itextpdf.text.Font(baseFont, 16, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontSmall = new com.itextpdf.text.Font(baseFont, 10);
            com.itextpdf.text.Font fontTitle = new com.itextpdf.text.Font(baseFont, 22, com.itextpdf.text.Font.BOLD);

            PacjentDAO pacjentDAO = new PacjentDAO();
            Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

            LekarzDAO lekarzDAO = new LekarzDAO();
            Lekarz lekarz = lekarzDAO.getLekarzById(wizyta.getIdLekarza());

            String safeNazwisko = pacjent.getNazwisko().replace(" ", "_")
                    .replace("ł", "l").replace("Ł", "L")
                    .replace("ż", "z").replace("Ż", "Z")
                    .replace("ź", "z").replace("Ź", "Z")
                    .replace("ć", "c").replace("Ć", "C")
                    .replace("ę", "e").replace("Ę", "E")
                    .replace("ś", "s").replace("Ś", "S")
                    .replace("ą", "a").replace("Ą", "A")
                    .replace("ń", "n").replace("Ń", "N")
                    .replace("ó", "o").replace("Ó", "O");

            String fileName = "src/skierowaniaPDF/Skierowanie_" + safeNazwisko + "_"
                    + wizyta.getDataWizyty().toLocalDate() + ".pdf";

            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            document.setMargins(50, 50, 90, 50);

            com.itextpdf.text.pdf.PdfWriter writer = com.itextpdf.text.pdf.PdfWriter.getInstance(
                    document,
                    new java.io.FileOutputStream(fileName)
            );
            writer.setRunDirection(com.itextpdf.text.pdf.PdfWriter.RUN_DIRECTION_LTR);

            writer.setPageEvent(new com.itextpdf.text.pdf.PdfPageEventHelper() {
                public void onEndPage(com.itextpdf.text.pdf.PdfWriter writer, com.itextpdf.text.Document document) {
                    try {
                        com.itextpdf.text.pdf.PdfPTable header = new com.itextpdf.text.pdf.PdfPTable(1);
                        header.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
                        header.setLockedWidth(true);

                        com.itextpdf.text.Phrase clinicName = new com.itextpdf.text.Phrase("PRZYCHODNIA SPECJALISTYCZNA", new com.itextpdf.text.Font(baseFont, 12, com.itextpdf.text.Font.BOLD));
                        com.itextpdf.text.Phrase clinicAddress = new com.itextpdf.text.Phrase("ul. Medyczna 123, 00-001 Warszawa", new com.itextpdf.text.Font(baseFont, 10));

                        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell();
                        cell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
                        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                        cell.setPaddingBottom(5);
                        cell.addElement(clinicName);
                        cell.addElement(clinicAddress);
                        header.addCell(cell);

                        header.writeSelectedRows(0, -1, document.leftMargin(), document.getPageSize().getHeight() - 40, writer.getDirectContent());

                        com.itextpdf.text.pdf.PdfPTable footer = new com.itextpdf.text.pdf.PdfPTable(1);
                        footer.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
                        footer.setLockedWidth(true);

                        com.itextpdf.text.Phrase footerText = new com.itextpdf.text.Phrase("Dokument wygenerowany elektronicznie - nie wymaga pieczątki", new com.itextpdf.text.Font(baseFont, 10));

                        com.itextpdf.text.pdf.PdfPCell footerCell = new com.itextpdf.text.pdf.PdfPCell(footerText);
                        footerCell.setBorder(com.itextpdf.text.Rectangle.TOP);
                        footerCell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                        footer.addCell(footerCell);

                        footer.writeSelectedRows(0, -1, document.leftMargin(), 30, writer.getDirectContent());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

            document.open();

            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("SKIEROWANIE LEKARSKIE", fontTitle);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            title.setSpacingBefore(20);
            title.setSpacingAfter(30);
            document.add(title);

            com.itextpdf.text.pdf.PdfPTable dataTable = new com.itextpdf.text.pdf.PdfPTable(2);
            dataTable.setWidthPercentage(100);
            dataTable.setWidths(new float[]{1, 3});
            dataTable.setSpacingBefore(10);
            dataTable.setSpacingAfter(20);

            addTableRow(dataTable, "Data wystawienia:", java.time.LocalDate.now().toString(), fontBold, fontNormal);
            addTableRow(dataTable, "Pacjent:", pacjent.getImie() + " " + pacjent.getNazwisko(), fontBold, fontNormal);
            addTableRow(dataTable, "PESEL:", pacjent.getPesel(), fontBold, fontNormal);
            addTableRow(dataTable, "Data urodzenia:", pacjent.getDataUrodzenia().toString(), fontBold, fontNormal);
            addTableRow(dataTable, "Adres:", pacjent.getAdres(), fontBold, fontNormal);
            addTableRow(dataTable, "Lekarz:", lekarz.getImie() + " " + lekarz.getNazwisko(), fontBold, fontNormal);
            addTableRow(dataTable, "Specjalizacja:", lekarz.getSpecjalizacja(), fontBold, fontNormal);
            addTableRow(dataTable, "Data wizyty:", wizyta.getDataWizyty().toLocalDate().toString(), fontBold, fontNormal);

            document.add(dataTable);

            com.itextpdf.text.Paragraph diagnosisTitle = new com.itextpdf.text.Paragraph("Rozpoznanie:", fontBold);
            diagnosisTitle.setSpacingBefore(15);
            document.add(diagnosisTitle);

            com.itextpdf.text.Paragraph diagnosisContent = new com.itextpdf.text.Paragraph(rozpoznanie, fontNormal);
            diagnosisContent.setIndentationLeft(20);
            diagnosisContent.setSpacingAfter(15);
            document.add(diagnosisContent);

            com.itextpdf.text.Paragraph referralTitle = new com.itextpdf.text.Paragraph("Treść skierowania:", fontBold);
            referralTitle.setSpacingBefore(10);
            document.add(referralTitle);

            com.itextpdf.text.Paragraph referralContent = new com.itextpdf.text.Paragraph(trescSkierowania, fontNormal);
            referralContent.setIndentationLeft(20);
            referralContent.setSpacingAfter(20);
            document.add(referralContent);

            com.itextpdf.text.Paragraph signature = new com.itextpdf.text.Paragraph();
            signature.add(new com.itextpdf.text.Chunk("\n\n\n"));
            signature.add(new com.itextpdf.text.Chunk("Podpis lekarza: ___________________________", fontBold));
            signature.add(new com.itextpdf.text.Chunk("\n\n"));
            signature.add(new com.itextpdf.text.Chunk(lekarz.getImie() + " " + lekarz.getNazwisko(), fontNormal));
            signature.add(new com.itextpdf.text.Chunk("\n"));
            signature.add(new com.itextpdf.text.Chunk(lekarz.getSpecjalizacja(), fontSmall));
            signature.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            document.add(signature);

            document.close();

            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(new java.io.File(fileName));
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Błąd", "Nie udało się wygenerować pliku PDF", Alert.AlertType.ERROR);
        }
    }

    private void otworzFormularzEdycjiRecepty(Recepta recepta, Wizyta wizyta, Stage parentStage) {
        // Tworzenie nowego okna dialogowego
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Edycja recepty");
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.initOwner(parentStage);

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));

        // Informacje o recepcie
        Label titleLabel = new Label("Edycja recepty nr " + recepta.getId());
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Informacje o wizycie
        PacjentDAO pacjentDAO = new PacjentDAO();
        Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

        Label pacjentLabel = new Label("Pacjent: " + pacjent.getImie() + " " + pacjent.getNazwisko());
        Label dataWizytyLabel = new Label("Data wizyty: " + wizyta.getDataWizyty());

        // Konwersja tekstów z przecinkami na listę leków, dawkowania i odpłatności
        List<Triple<TextField, TextField, TextField>> lekiDawkowanieOdplatnoscFields = new ArrayList<>();
        VBox lekiContainer = new VBox(10);
        lekiContainer.setPadding(new Insets(0, 0, 10, 0));

        // Przetworzenie istniejących danych recepty
        String[] leki = recepta.getLeki().split(", ");
        String[] dawkowania = recepta.getDawkowanie().split(", ");
        String[] odplatnosci = recepta.getOdplatnosc().split(", ");

        // Dodawanie pól dla każdego leku
        for (int i = 0; i < leki.length; i++) {
            HBox lekRow = new HBox(10);
            TextField lekField = new TextField(leki[i]);
            lekField.setPromptText("Nazwa leku");
            lekField.setPrefWidth(150);

            TextField dawkowanieField = new TextField(i < dawkowania.length ? dawkowania[i] : "");
            dawkowanieField.setPromptText("Dawkowanie");
            dawkowanieField.setPrefWidth(200);

            TextField odplatnoscField = new TextField(i < odplatnosci.length ? odplatnosci[i] : "");
            odplatnoscField.setPromptText("Odpłatność");
            odplatnoscField.setPrefWidth(100);

            Button usunBtn = new Button("Usuń");
            usunBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            usunBtn.setOnAction(e -> {
                lekiContainer.getChildren().remove(lekRow);
                lekiDawkowanieOdplatnoscFields.remove(new Triple<>(lekField, dawkowanieField, odplatnoscField));
            });

            lekRow.getChildren().addAll(lekField, dawkowanieField, odplatnoscField, usunBtn);
            lekiContainer.getChildren().add(lekRow);
            lekiDawkowanieOdplatnoscFields.add(new Triple<>(lekField, dawkowanieField, odplatnoscField));
        }

        // Funkcja dodająca nowe pole dla leku, dawkowania i odpłatności
        Button dodajLekBtn = new Button("+ Dodaj kolejny lek");
        dodajLekBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        dodajLekBtn.setOnAction(e -> {
            HBox lekRow = new HBox(10);
            TextField lekField = new TextField();
            lekField.setPromptText("Nazwa leku");
            lekField.setPrefWidth(150);

            TextField dawkowanieField = new TextField();
            dawkowanieField.setPromptText("Dawkowanie");
            dawkowanieField.setPrefWidth(200);

            TextField odplatnoscField = new TextField();
            odplatnoscField.setPromptText("Odpłatność");
            odplatnoscField.setPrefWidth(100);

            Button usunBtn = new Button("Usuń");
            usunBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            usunBtn.setOnAction(event -> {
                lekiContainer.getChildren().remove(lekRow);
                lekiDawkowanieOdplatnoscFields.remove(new Triple<>(lekField, dawkowanieField, odplatnoscField));
            });

            lekRow.getChildren().addAll(lekField, dawkowanieField, odplatnoscField, usunBtn);
            lekiContainer.getChildren().add(lekRow);
            lekiDawkowanieOdplatnoscFields.add(new Triple<>(lekField, dawkowanieField, odplatnoscField));
        });

        ScrollPane scrollPane = new ScrollPane(lekiContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(200);

        // Pole na uwagi
        Label uwagiLabel = new Label("Uwagi:");
        TextArea uwagiField = new TextArea(recepta.getUwagi());
        uwagiField.setPromptText("Uwagi");
        uwagiField.setPrefRowCount(3);

        // Przyciski
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);

        Button cancelButton = new Button("Anuluj");
        cancelButton.setOnAction(e -> dialogStage.close());

        Button saveButton = new Button("Zapisz zmiany");
        saveButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white;");

        saveButton.setOnAction(e -> {
            // Zbieranie danych z formularza
            List<Triple<String, String, String>> lekiDawkowanieOdplatnosc = new ArrayList<>();
            for (Triple<TextField, TextField, TextField> triple : lekiDawkowanieOdplatnoscFields) {
                String lek = triple.getKey().getText().trim();
                String dawkowanie = triple.getValue().getText().trim();
                String odplatnosc = triple.getThird().getText().trim();
                if (!lek.isEmpty()) {
                    lekiDawkowanieOdplatnosc.add(new Triple<>(lek, dawkowanie, odplatnosc));
                }
            }

            // Walidacja
            if (lekiDawkowanieOdplatnosc.isEmpty()) {
                showAlert("Błąd", "Musisz dodać przynajmniej jeden lek", Alert.AlertType.ERROR);
                return;
            }

            // Konwertowanie listy leków, dawkowań i odpłatności do formatu tekstowego
            StringBuilder lekiSB = new StringBuilder();
            StringBuilder dawkowanieSB = new StringBuilder();
            StringBuilder odplatnoscSB = new StringBuilder();

            for (Triple<String, String, String> triple : lekiDawkowanieOdplatnosc) {
                if (lekiSB.length() > 0) {
                    lekiSB.append(", ");
                    dawkowanieSB.append(", ");
                    odplatnoscSB.append(", ");
                }
                lekiSB.append(triple.getKey());
                dawkowanieSB.append(triple.getValue());
                odplatnoscSB.append(triple.getThird());
            }

            // Zapisywanie zmian
            ReceptaDAO dao = new ReceptaDAO();
            boolean success = dao.aktualizujRecepte(
                recepta.getId(),
                lekiSB.toString(),
                dawkowanieSB.toString(),
                odplatnoscSB.toString(),
                uwagiField.getText()
            );

            if (success) {
                // Aktualizacja obiektu recepty w pamięci
                recepta.setLeki(lekiSB.toString());
                recepta.setDawkowanie(dawkowanieSB.toString());
                recepta.setOdplatnosc(odplatnoscSB.toString());
                recepta.setUwagi(uwagiField.getText());

                // Regeneracja PDF
                try {
                    generujPDFRecepty(wizyta, lekiDawkowanieOdplatnosc, recepta.getUwagi());
                    showAlert("Sukces", "Recepta została zaktualizowana", Alert.AlertType.INFORMATION);
                    dialogStage.close();
                } catch (Exception ex) {
                    showAlert("Błąd", "Zapisano zmiany, ale nie udało się wygenerować PDF: " + ex.getMessage(), Alert.AlertType.WARNING);
                    dialogStage.close();
                }
            } else {
                showAlert("Błąd", "Nie udało się zaktualizować recepty", Alert.AlertType.ERROR);
            }
        });

        buttonBar.getChildren().addAll(cancelButton, saveButton);

        // Dodanie elementów do głównego układu
        VBox formBox = new VBox(10);
        formBox.getChildren().addAll(
                new Label("Leki i dawkowanie:"),
                scrollPane,
                dodajLekBtn,
                uwagiLabel,
                uwagiField
        );

        // Dodanie elementów do głównego układu
        mainLayout.getChildren().addAll(
                titleLabel, 
                new Separator(), 
                pacjentLabel, 
                dataWizytyLabel, 
                new Separator(), 
                formBox, 
                buttonBar);

        Scene scene = new Scene(mainLayout, 600, 500);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    private void generujPDFRecepty(Wizyta wizyta, List<Triple<String, String, String>> lekiDawkowanieOdplatnosc, String uwagi) {
        try {
            new File("src/receptyPDF").mkdirs();

            String fontPath = "c:/windows/fonts/arial.ttf";
            BaseFont baseFont = BaseFont.createFont(
                    fontPath,
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED
            );

            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(baseFont, 12);
            com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(baseFont, 12, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontHeader = new com.itextpdf.text.Font(baseFont, 16, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontSmall = new com.itextpdf.text.Font(baseFont, 10);
            com.itextpdf.text.Font fontTitle = new com.itextpdf.text.Font(baseFont, 22, com.itextpdf.text.Font.BOLD);

            PacjentDAO pacjentDAO = new PacjentDAO();
            Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

            LekarzDAO lekarzDAO = new LekarzDAO();
            Lekarz lekarz = lekarzDAO.getLekarzById(wizyta.getIdLekarza());

            String safeNazwisko = pacjent.getNazwisko().replace(" ", "_")
                    .replace("ł", "l").replace("Ł", "L")
                    .replace("ż", "z").replace("Ż", "Z")
                    .replace("ź", "z").replace("Ź", "Z")
                    .replace("ć", "c").replace("Ć", "C")
                    .replace("ę", "e").replace("Ę", "E")
                    .replace("ś", "s").replace("Ś", "S")
                    .replace("ą", "a").replace("Ą", "A")
                    .replace("ń", "n").replace("Ń", "N")
                    .replace("ó", "o").replace("Ó", "O");

            String fileName = "src/receptyPDF/Recepta_" + safeNazwisko + "_"
                    + wizyta.getDataWizyty().toLocalDate() + ".pdf";

            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            document.setMargins(50, 50, 90, 50);

            com.itextpdf.text.pdf.PdfWriter writer = com.itextpdf.text.pdf.PdfWriter.getInstance(
                    document,
                    new java.io.FileOutputStream(fileName)
            );
            writer.setRunDirection(com.itextpdf.text.pdf.PdfWriter.RUN_DIRECTION_LTR);

            writer.setPageEvent(new com.itextpdf.text.pdf.PdfPageEventHelper() {
                public void onEndPage(com.itextpdf.text.pdf.PdfWriter writer, com.itextpdf.text.Document document) {
                    try {
                        com.itextpdf.text.pdf.PdfPTable header = new com.itextpdf.text.pdf.PdfPTable(1);
                        header.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
                        header.setLockedWidth(true);

                        com.itextpdf.text.Phrase clinicName = new com.itextpdf.text.Phrase("PRZYCHODNIA SPECJALISTYCZNA", new com.itextpdf.text.Font(baseFont, 12, com.itextpdf.text.Font.BOLD));
                        com.itextpdf.text.Phrase clinicAddress = new com.itextpdf.text.Phrase("ul. Medyczna 123, 00-001 Warszawa", new com.itextpdf.text.Font(baseFont, 10));

                        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell();
                        cell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
                        cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                        cell.setPaddingBottom(5);
                        cell.addElement(clinicName);
                        cell.addElement(clinicAddress);
                        header.addCell(cell);

                        header.writeSelectedRows(0, -1, document.leftMargin(), document.getPageSize().getHeight() - 40, writer.getDirectContent());

                        com.itextpdf.text.pdf.PdfPTable footer = new com.itextpdf.text.pdf.PdfPTable(1);
                        footer.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
                        footer.setLockedWidth(true);

                        com.itextpdf.text.Phrase footerText = new com.itextpdf.text.Phrase("Dokument wygenerowany elektronicznie - nie wymaga pieczątki", new com.itextpdf.text.Font(baseFont, 10));

                        com.itextpdf.text.pdf.PdfPCell footerCell = new com.itextpdf.text.pdf.PdfPCell(footerText);
                        footerCell.setBorder(com.itextpdf.text.Rectangle.TOP);
                        footerCell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                        footer.addCell(footerCell);

                        footer.writeSelectedRows(0, -1, document.leftMargin(), 30, writer.getDirectContent());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

            document.open();

            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("RECEPTA LEKARSKA", fontTitle);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            title.setSpacingBefore(20);
            title.setSpacingAfter(30);
            document.add(title);

            com.itextpdf.text.pdf.PdfPTable dataTable = new com.itextpdf.text.pdf.PdfPTable(2);
            dataTable.setWidthPercentage(100);
            dataTable.setWidths(new float[]{1, 3});
            dataTable.setSpacingBefore(10);
            dataTable.setSpacingAfter(20);

            addTableRow(dataTable, "Data wystawienia:", java.time.LocalDate.now().toString(), fontBold, fontNormal);
            addTableRow(dataTable, "Pacjent:", pacjent.getImie() + " " + pacjent.getNazwisko(), fontBold, fontNormal);
            addTableRow(dataTable, "PESEL:", pacjent.getPesel(), fontBold, fontNormal);
            addTableRow(dataTable, "Data urodzenia:", pacjent.getDataUrodzenia().toString(), fontBold, fontNormal);
            addTableRow(dataTable, "Adres:", pacjent.getAdres(), fontBold, fontNormal);
            addTableRow(dataTable, "Lekarz:", lekarz.getImie() + " " + lekarz.getNazwisko(), fontBold, fontNormal);
            addTableRow(dataTable, "Specjalizacja:", lekarz.getSpecjalizacja(), fontBold, fontNormal);
            addTableRow(dataTable, "Data wizyty:", wizyta.getDataWizyty().toLocalDate().toString(), fontBold, fontNormal);

            document.add(dataTable);

            com.itextpdf.text.Paragraph lekiTitle = new com.itextpdf.text.Paragraph("Przepisane leki i dawkowanie:", fontBold);
            lekiTitle.setSpacingBefore(15);
            document.add(lekiTitle);

            // Tabela dla leków, dawkowania i odpłatności
            com.itextpdf.text.pdf.PdfPTable lekiTable = new com.itextpdf.text.pdf.PdfPTable(3);
            lekiTable.setWidthPercentage(100);
            lekiTable.setWidths(new float[]{1, 2, 1});
            lekiTable.setSpacingBefore(10);
            lekiTable.setSpacingAfter(15);

            // Nagłówki tabeli
            com.itextpdf.text.pdf.PdfPCell lekHeader = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Lek", fontBold));
            lekHeader.setBackgroundColor(new com.itextpdf.text.BaseColor(240, 240, 240));
            lekHeader.setPadding(5);

            com.itextpdf.text.pdf.PdfPCell dawkowanieHeader = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Dawkowanie", fontBold));
            dawkowanieHeader.setBackgroundColor(new com.itextpdf.text.BaseColor(240, 240, 240));
            dawkowanieHeader.setPadding(5);

            com.itextpdf.text.pdf.PdfPCell odplatnoscHeader = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase("Odpłatność", fontBold));
            odplatnoscHeader.setBackgroundColor(new com.itextpdf.text.BaseColor(240, 240, 240));
            odplatnoscHeader.setPadding(5);

            lekiTable.addCell(lekHeader);
            lekiTable.addCell(dawkowanieHeader);
            lekiTable.addCell(odplatnoscHeader);

            // Dodawanie leków do tabeli
            for (Triple<String, String, String> lek : lekiDawkowanieOdplatnosc) {
                com.itextpdf.text.pdf.PdfPCell lekCell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(lek.getKey(), fontNormal));
                lekCell.setPadding(5);
                lekiTable.addCell(lekCell);

                com.itextpdf.text.pdf.PdfPCell dawkowanieCell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(lek.getValue(), fontNormal));
                dawkowanieCell.setPadding(5);
                lekiTable.addCell(dawkowanieCell);

                com.itextpdf.text.pdf.PdfPCell odplatnoscCell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(lek.getThird(), fontNormal));
                odplatnoscCell.setPadding(5);
                lekiTable.addCell(odplatnoscCell);
            }

            document.add(lekiTable);

            if (uwagi != null && !uwagi.isEmpty()) {
                com.itextpdf.text.Paragraph uwagiTitle = new com.itextpdf.text.Paragraph("Uwagi:", fontBold);
                uwagiTitle.setSpacingBefore(10);
                document.add(uwagiTitle);

                com.itextpdf.text.Paragraph uwagiContent = new com.itextpdf.text.Paragraph(uwagi, fontNormal);
                uwagiContent.setIndentationLeft(20);
                uwagiContent.setSpacingAfter(20);
                document.add(uwagiContent);
            }

            com.itextpdf.text.Paragraph signature = new com.itextpdf.text.Paragraph();
            signature.add(new com.itextpdf.text.Chunk("\n\n\n"));
            signature.add(new com.itextpdf.text.Chunk("Podpis lekarza: ___________________________", fontBold));
            signature.add(new com.itextpdf.text.Chunk("\n\n"));
            signature.add(new com.itextpdf.text.Chunk(lekarz.getImie() + " " + lekarz.getNazwisko(), fontNormal));
            signature.add(new com.itextpdf.text.Chunk("\n"));
            signature.add(new com.itextpdf.text.Chunk(lekarz.getSpecjalizacja(), fontSmall));
            signature.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            document.add(signature);

            document.close();

            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(new java.io.File(fileName));
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Błąd", "Nie udało się wygenerować pliku PDF", Alert.AlertType.ERROR);
        }
    }

    private void addTableRow(com.itextpdf.text.pdf.PdfPTable table, String label, String value,
                             com.itextpdf.text.Font labelFont, com.itextpdf.text.Font valueFont) {
        com.itextpdf.text.pdf.PdfPCell labelCell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(label, labelFont));
        labelCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
        labelCell.setPaddingBottom(5);

        com.itextpdf.text.pdf.PdfPCell valueCell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(value, valueFont));
        valueCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
        valueCell.setPaddingBottom(5);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void przegladajSkierowania() {
        try {
            File folder = new File("src/skierowaniaPDF");
            File[] skierowania = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));

            if (skierowania == null || skierowania.length == 0) {
                showAlert("Informacja", "Brak skierowań w systemie", Alert.AlertType.INFORMATION);
                return;
            }

            Arrays.sort(skierowania, (f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()));

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Lista skierowań");

            VBox dialogVBox = new VBox(10);
            dialogVBox.setPadding(new Insets(15));

            TextField searchField = new TextField();
            searchField.setPromptText("Wyszukaj skierowanie po nazwisku...");
            searchField.setPrefWidth(300);

            ListView<String> listView = new ListView<>();
            for (File skierowanie : skierowania) {
                listView.getItems().add(skierowanie.getName());
            }

            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                listView.getItems().clear();
                for (File skierowanie : skierowania) {
                    if (skierowanie.getName().toLowerCase().contains(newVal.toLowerCase())) {
                        listView.getItems().add(skierowanie.getName());
                    }
                }
            });

            listView.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    String selected = listView.getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        try {
                            Desktop.getDesktop().open(new File(folder, selected));
                        } catch (IOException e) {
                            showAlert("Błąd", "Nie można otworzyć pliku", Alert.AlertType.ERROR);
                        }
                    }
                }
            });

            Button openBtn = new Button("Otwórz wybrane");
            openBtn.setOnAction(e -> {
                String selected = listView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    try {
                        Desktop.getDesktop().open(new File(folder, selected));
                    } catch (IOException ex) {
                        showAlert("Błąd", "Nie można otworzyć pliku", Alert.AlertType.ERROR);
                    }
                }
            });

            dialogVBox.getChildren().addAll(searchField, listView, openBtn);

            Scene scene = new Scene(dialogVBox, 400, 300);
            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.showAndWait();

        } catch (Exception e) {
            showAlert("Błąd", "Błąd podczas wczytywania skierowań: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void przegladajRecepty() {
        try {
            // Pobieramy recepty z bazy danych
            ReceptaDAO receptaDAO = new ReceptaDAO();
            List<Wizyta> wizyty = new ArrayList<>();

            // Pobieramy wszystkie wizyty lekarza
            WizytaDAO wizytaDAO = new WizytaDAO();
            wizyty = wizytaDAO.getWizytyDlaLekarza(idLekarza);

            // Lista przechowująca wszystkie recepty
            List<Recepta> listaRecept = new ArrayList<>();
            Map<Integer, Wizyta> mapaWizyt = new HashMap<>();

            // Pobieramy recepty dla każdej wizyty
            for (Wizyta wizyta : wizyty) {
                List<Recepta> receptyWizyty = receptaDAO.getReceptyDlaWizyty(wizyta.getId());
                listaRecept.addAll(receptyWizyty);
                for (Recepta recepta : receptyWizyty) {
                    mapaWizyt.put(recepta.getId(), wizyta);
                }
            }

            if (listaRecept.isEmpty()) {
                showAlert("Informacja", "Brak recept w systemie", Alert.AlertType.INFORMATION);
                return;
            }

            // Sortujemy recepty po ID (najnowsze pierwsze)
            listaRecept.sort((r1, r2) -> Integer.compare(r2.getId(), r1.getId()));

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Lista recept");

            VBox dialogVBox = new VBox(10);
            dialogVBox.setPadding(new Insets(15));

            TextField searchField = new TextField();
            searchField.setPromptText("Wyszukaj receptę po lekach...");
            searchField.setPrefWidth(300);

            // Tworzymy TableView dla recept z kolumnami
            TableView<Recepta> receptaTable = new TableView<>();
            receptaTable.setPrefHeight(400);

            TableColumn<Recepta, Integer> idCol = new TableColumn<>("ID");
            idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
            idCol.setPrefWidth(40);

            TableColumn<Recepta, String> lekiCol = new TableColumn<>("Leki");
            lekiCol.setCellValueFactory(new PropertyValueFactory<>("leki"));
            lekiCol.setPrefWidth(150);

            TableColumn<Recepta, String> dawkowanieCol = new TableColumn<>("Dawkowanie");
            dawkowanieCol.setCellValueFactory(new PropertyValueFactory<>("dawkowanie"));
            dawkowanieCol.setPrefWidth(150);

            TableColumn<Recepta, String> odplatnoscCol = new TableColumn<>("Odpłatność");
            odplatnoscCol.setCellValueFactory(new PropertyValueFactory<>("odplatnosc"));
            odplatnoscCol.setPrefWidth(100);

            TableColumn<Recepta, String> uwagiCol = new TableColumn<>("Uwagi");
            uwagiCol.setCellValueFactory(new PropertyValueFactory<>("uwagi"));
            uwagiCol.setPrefWidth(150);

            receptaTable.getColumns().addAll(idCol, lekiCol, dawkowanieCol, odplatnoscCol, uwagiCol);
            receptaTable.getItems().addAll(listaRecept);

            // Filtrowanie recept po wpisanym tekście
            FilteredList<Recepta> filteredList = new FilteredList<>(FXCollections.observableArrayList(listaRecept), p -> true);

            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                filteredList.setPredicate(recepta -> {
                    if (newVal == null || newVal.isEmpty()) {
                        return true;
                    }

                    String lowerCaseFilter = newVal.toLowerCase();
                    if (recepta.getLeki().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    } else if (recepta.getDawkowanie().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    } else if (recepta.getOdplatnosc().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    } else if (recepta.getUwagi() != null && recepta.getUwagi().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    }
                    return false;
                });
                receptaTable.setItems(filteredList);
            });

            receptaTable.setItems(filteredList);

            // Podwójne kliknięcie otwiera receptę do edycji
            receptaTable.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    Recepta selectedRecepta = receptaTable.getSelectionModel().getSelectedItem();
                    if (selectedRecepta != null) {
                        otworzFormularzEdycjiRecepty(selectedRecepta, mapaWizyt.get(selectedRecepta.getId()), dialogStage);
                    }
                }
            });

            // Przyciski akcji
            HBox buttonBar = new HBox(10);

            Button editBtn = new Button("Edytuj receptę");
            editBtn.setOnAction(e -> {
                Recepta selectedRecepta = receptaTable.getSelectionModel().getSelectedItem();
                if (selectedRecepta != null) {
                    otworzFormularzEdycjiRecepty(selectedRecepta, mapaWizyt.get(selectedRecepta.getId()), dialogStage);
                } else {
                    showAlert("Informacja", "Wybierz receptę do edycji", Alert.AlertType.INFORMATION);
                }
            });

            Button showPdfBtn = new Button("Podgląd PDF");
            showPdfBtn.setOnAction(e -> {
                Recepta selectedRecepta = receptaTable.getSelectionModel().getSelectedItem();
                if (selectedRecepta != null) {
                    // Pobieramy dane pacjenta i lekarza dla wizyty
                    Wizyta wizyta = mapaWizyt.get(selectedRecepta.getId());
                    if (wizyta != null) {
                        try {
                            // Generujemy nowy PDF recepty
                            List<Triple<String, String, String>> lekiDawkowanieOdplatnosc = new ArrayList<>();
                            lekiDawkowanieOdplatnosc.add(new Triple<>(selectedRecepta.getLeki(), 
                                                                    selectedRecepta.getDawkowanie(), 
                                                                    selectedRecepta.getOdplatnosc()));

                            generujPDFRecepty(wizyta, lekiDawkowanieOdplatnosc, selectedRecepta.getUwagi());
                        } catch (Exception ex) {
                            showAlert("Błąd", "Nie można wygenerować podglądu recepty: " + ex.getMessage(), Alert.AlertType.ERROR);
                        }
                    }
                } else {
                    showAlert("Informacja", "Wybierz receptę do podglądu", Alert.AlertType.INFORMATION);
                }
            });

            Button deleteBtn = new Button("Usuń receptę");
            deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            deleteBtn.setOnAction(e -> {
                Recepta selectedRecepta = receptaTable.getSelectionModel().getSelectedItem();
                if (selectedRecepta != null) {
                    Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmDialog.setTitle("Potwierdzenie");
                    confirmDialog.setHeaderText("Usuwanie recepty");
                    confirmDialog.setContentText("Czy na pewno chcesz usunąć wybraną receptę?");

                    Optional<ButtonType> result = confirmDialog.showAndWait();
                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        ReceptaDAO dao = new ReceptaDAO();
                        if (dao.usunRecepte(selectedRecepta.getId())) {
                            filteredList.getSource().remove(selectedRecepta);
                            receptaTable.refresh();
                            showAlert("Sukces", "Recepta została usunięta", Alert.AlertType.INFORMATION);
                        } else {
                            showAlert("Błąd", "Nie udało się usunąć recepty", Alert.AlertType.ERROR);
                        }
                    }
                } else {
                    showAlert("Informacja", "Wybierz receptę do usunięcia", Alert.AlertType.INFORMATION);
                }
            });

            buttonBar.getChildren().addAll(editBtn, showPdfBtn, deleteBtn);
            buttonBar.setAlignment(Pos.CENTER);

            dialogVBox.getChildren().addAll(searchField, receptaTable, buttonBar);

            Scene scene = new Scene(dialogVBox, 650, 500);
            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Błąd", "Błąd podczas wczytywania recept: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

            public boolean czyMaSkierowanie(Wizyta wizyta) {
        File folder = new File("src/skierowaniaPDF");
        if (!folder.exists()) {
            return false;
        }

        PacjentDAO pacjentDAO = new PacjentDAO();
        Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

        if (pacjent == null) {
            return false;
        }

        String safeNazwisko = pacjent.getNazwisko().replace(" ", "_")
                .replace("ł", "l").replace("Ł", "L")
                .replace("ż", "z").replace("Ż", "Z")
                .replace("ź", "z").replace("Ź", "Z")
                .replace("ć", "c").replace("Ć", "C")
                .replace("ę", "e").replace("Ę", "E")
                .replace("ś", "s").replace("Ś", "S")
                .replace("ą", "a").replace("Ą", "A")
                .replace("ń", "n").replace("Ń", "N")
                .replace("ó", "o").replace("Ó", "O");

        String expectedFileNameStart = "Skierowanie_" + safeNazwisko + "_" + wizyta.getDataWizyty().toLocalDate();

        File[] matchingFiles = folder.listFiles((dir, name) ->
                name.startsWith(expectedFileNameStart) && name.toLowerCase().endsWith(".pdf"));

        return matchingFiles != null && matchingFiles.length > 0;
    }

            public boolean czyMaRecepte(Wizyta wizyta) {
        File folder = new File("src/receptyPDF");
        if (!folder.exists()) {
            return false;
        }

        PacjentDAO pacjentDAO = new PacjentDAO();
        Pacjent pacjent = pacjentDAO.getPacjentById(wizyta.getIdPacjenta());

        if (pacjent == null) {
            return false;
        }

        String safeNazwisko = pacjent.getNazwisko().replace(" ", "_")
                .replace("ł", "l").replace("Ł", "L")
                .replace("ż", "z").replace("Ż", "Z")
                .replace("ź", "z").replace("Ź", "Z")
                .replace("ć", "c").replace("Ć", "C")
                .replace("ę", "e").replace("Ę", "E")
                .replace("ś", "s").replace("Ś", "S")
                .replace("ą", "a").replace("Ą", "A")
                .replace("ń", "n").replace("Ń", "N")
                .replace("ó", "o").replace("Ó", "O");

        String expectedFileNameStart = "Recepta_" + safeNazwisko + "_" + wizyta.getDataWizyty().toLocalDate();

        File[] matchingFiles = folder.listFiles((dir, name) ->
                name.startsWith(expectedFileNameStart) && name.toLowerCase().endsWith(".pdf"));

        return matchingFiles != null && matchingFiles.length > 0;
    }
}