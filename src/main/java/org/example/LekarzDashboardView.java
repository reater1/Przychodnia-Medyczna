package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.sql.Date;
import java.time.LocalTime;
import java.util.List;

public class LekarzDashboardView {

    private int idLekarza;

    public void show(Stage primaryStage, String email, int idLekarza) {
        this.idLekarza = idLekarza;
        primaryStage.setTitle("Panel Lekarza");

        // Górny panel powitalny z przyciskiem wylogowania
        Label greetingLabel = new Label("Witaj, doktorze!");
        greetingLabel.setFont(new Font("Arial", 18));

        Label emailLabel = new Label("Zalogowany jako: " + email);
        emailLabel.setFont(new Font("Arial", 14));
        emailLabel.setStyle("-fx-text-fill: gray;");

        VBox textBox = new VBox(5, greetingLabel, emailLabel);

        Button logoutButton = new Button("Wyloguj się");
        logoutButton.setOnAction(e -> {
            LoginView.show(primaryStage);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(10, textBox, spacer, logoutButton);
        topBar.setPadding(new Insets(15, 15, 0, 15));
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Zakładki
        TabPane tabPane = new TabPane();

        Tab visitsTab = new Tab("Moje wizyty", createVisitsTab());
        visitsTab.setClosable(false);

        Tab patientsTab = new Tab("Pacjenci", createPatientsTab());
        patientsTab.setClosable(false);

        Tab scheduleTab = new Tab("Harmonogram", createScheduleTab());
        scheduleTab.setClosable(false);

        Tab messagesTab = new Tab("Wiadomości", createMessagesTab());
        messagesTab.setClosable(false);

        Tab statsTab = new Tab("Statystyki", createStatsTab());
        statsTab.setClosable(false);

        tabPane.getTabs().addAll(visitsTab, patientsTab, scheduleTab, messagesTab, statsTab);

        VBox mainLayout = new VBox(10, topBar, tabPane);
        mainLayout.setPadding(new Insets(10));

        Scene scene = new Scene(mainLayout, 1000, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createVisitsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Lista zaplanowanych wizyt");
        title.setFont(new Font("Arial", 20));

        TableView<String> visitsTable = new TableView<>();
        visitsTable.setPrefHeight(400);
        visitsTable.setPlaceholder(new Label("Brak zaplanowanych wizyt."));

        Button viewBtn = new Button("Szczegóły");
        Button cancelBtn = new Button("Anuluj wizytę");

        HBox buttons = new HBox(10, viewBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, visitsTable, buttons);
        return layout;
    }

    private VBox createPatientsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Lista pacjentów");
        title.setFont(new Font("Arial", 20));

        TableView<String> patientsTable = new TableView<>();
        patientsTable.setPrefHeight(400);
        patientsTable.setPlaceholder(new Label("Brak przypisanych pacjentów."));

        Button viewHistoryBtn = new Button("Historia leczenia");
        Button contactBtn = new Button("Skontaktuj się");

        HBox buttons = new HBox(10, viewHistoryBtn, contactBtn);
        buttons.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, patientsTable, buttons);
        return layout;
    }

    private VBox createScheduleTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Ustaw swój harmonogram pracy");
        title.setFont(new Font("Arial", 20));

        // Kalendarz do wyboru dni
        DatePicker datePicker = new DatePicker();
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                // Możesz dodać specjalne style dla dni, w których lekarz pracuje
            }
        });

        // Godziny pracy
        Label hoursLabel = new Label("Godziny pracy:");
        Spinner<Integer> startHourSpinner = new Spinner<>(6, 22, 8);
        Spinner<Integer> startMinuteSpinner = new Spinner<>(0, 59, 0);
        Spinner<Integer> endHourSpinner = new Spinner<>(6, 22, 16);
        Spinner<Integer> endMinuteSpinner = new Spinner<>(0, 59, 0);

        HBox hoursBox = new HBox(5,
                startHourSpinner, new Label(":"), startMinuteSpinner,
                new Label(" - "),
                endHourSpinner, new Label(":"), endMinuteSpinner
        );
        hoursBox.setAlignment(Pos.CENTER);

        // Przycisk dodania dnia pracy
        Button addDayBtn = new Button("Dodaj dzień pracy");
        addDayBtn.setOnAction(e -> {
            LocalDate selectedDate = datePicker.getValue();
            if (selectedDate != null) {
                LocalTime startTime = LocalTime.of(startHourSpinner.getValue(), startMinuteSpinner.getValue());
                LocalTime endTime = LocalTime.of(endHourSpinner.getValue(), endMinuteSpinner.getValue());

                HarmonogramDAO dao = new HarmonogramDAO();
                boolean success = dao.dodajHarmonogram(idLekarza, selectedDate, startTime, endTime);

                if (success) {
                    new Alert(Alert.AlertType.INFORMATION, "Dodano dzień pracy do harmonogramu").showAndWait();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Nie udało się dodać dnia pracy").showAndWait();
                }
            } else {
                new Alert(Alert.AlertType.WARNING, "Wybierz datę").showAndWait();
            }
        });

        // Przycisk usunięcia dnia pracy
        Button removeDayBtn = new Button("Usuń dzień pracy");
        removeDayBtn.setOnAction(e -> {
            LocalDate selectedDate = datePicker.getValue();
            if (selectedDate != null) {
                HarmonogramDAO dao = new HarmonogramDAO();
                boolean success = dao.usunHarmonogram(idLekarza, selectedDate);

                if (success) {
                    new Alert(Alert.AlertType.INFORMATION, "Usunięto dzień pracy z harmonogramu").showAndWait();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Nie udało się usunąć dnia pracy").showAndWait();
                }
            } else {
                new Alert(Alert.AlertType.WARNING, "Wybierz datę").showAndWait();
            }
        });

        // Lista dni pracy
        ListView<String> scheduleList = new ListView<>();
        scheduleList.setPrefHeight(300);

        // Przycisk odświeżania listy
        Button refreshBtn = new Button("Odśwież listę");
        refreshBtn.setOnAction(e -> {
            HarmonogramDAO dao = new HarmonogramDAO();
            List<Harmonogram> harmonogram = dao.getHarmonogramLekarza(idLekarza);
            scheduleList.getItems().clear();

            for (Harmonogram h : harmonogram) {
                scheduleList.getItems().add(h.getData() + ": " + h.getGodzinaStart() + " - " + h.getGodzinaKoniec());
            }
        });

        HBox buttonsBox = new HBox(10, addDayBtn, removeDayBtn, refreshBtn);
        buttonsBox.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(
                title,
                new Label("Wybierz datę:"),
                datePicker,
                hoursLabel,
                hoursBox,
                buttonsBox,
                new Label("Twój harmonogram:"),
                scheduleList
        );

        return layout;
    }

    private VBox createMessagesTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Wiadomości od pacjentów");
        title.setFont(new Font("Arial", 20));

        ListView<String> messagesList = new ListView<>();
        messagesList.setPrefHeight(400);
        messagesList.getItems().addAll("[Brak wiadomości]");

        Button replyBtn = new Button("Odpowiedz");

        HBox buttons = new HBox(10, replyBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        layout.getChildren().addAll(title, messagesList, buttons);
        return layout;
    }

    private VBox createStatsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Statystyki pracy");
        title.setFont(new Font("Arial", 20));

        Label placeholder = new Label("Wkrótce pojawią się tutaj dane statystyczne.");
        placeholder.setStyle("-fx-text-fill: gray;");

        layout.getChildren().addAll(title, placeholder);
        return layout;
    }
}