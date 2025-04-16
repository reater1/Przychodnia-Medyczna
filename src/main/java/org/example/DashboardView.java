package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardView {

    public static void show(Stage primaryStage, String username) {
        Label title = new Label("👩‍⚕️ Zalogowano jako, " + username + "!");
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
        Button patientsBtn = createMenuButton("👥 Pacjenci");

        VBox sideMenu = new VBox(20, addPatientBtn, scheduleVisitBtn, patientsBtn);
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
        primaryStage.setTitle("Panel Recepcjonistki");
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

            Label peselLabel = new Label("PESEL:");
            TextField peselField = new TextField();
            stylPole(peselField);

            Label dataUrodzLabel = new Label("Data urodzenia:");
            DatePicker dataUrodzeniaPicker = new DatePicker();
            dataUrodzeniaPicker.setStyle("-fx-background-radius: 6;");

            Label adresLabel = new Label("Adres:");
            TextField adresField = new TextField();
            stylPole(adresField);

            Label telLabel = new Label("Numer telefonu:");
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
                        statusLabel.setText("❌ Błąd zapisu pacjenta do bazy danych.");
                    }
                } else {
                    statusLabel.setTextFill(Color.FIREBRICK);
                    statusLabel.setText("❗ Uzupełnij wszystkie pola.");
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
            Label calendarLabel = new Label("📅 Umawianie wizyty (tutaj będzie kalendarz)");
            calendarLabel.setFont(new Font("Segoe UI", 18));
            centerContent.getChildren().add(calendarLabel);
        });

        patientsBtn.setOnAction(e -> {
            centerContent.getChildren().clear();

            PacjentDAO pacjentDAO = new PacjentDAO();
            List<Pacjent> pacjenci = pacjentDAO.getPacjenci();

            List<String> patients = pacjenci.stream()
                    .map(p -> "Imię: " + p.getImie() + "\n" +
                            "Nazwisko: " + p.getNazwisko() + "\n" +
                            "PESEL: " + p.getPesel() + "\n" +
                            "Data urodzenia: " + p.getDataUrodzenia() + "\n" +
                            "Adres: " + p.getAdres() + "\n" +
                            "Numer telefonu: " + p.getTelefon())
                    .collect(Collectors.toList());

            TextField searchField = new TextField();
            searchField.setPromptText("Szukaj pacjenta...");
            searchField.setMaxWidth(300);

            ListView<String> patientList = new ListView<>();
            patientList.getItems().addAll(patients);

            // 🔹 Dopasowanie do dostępnego miejsca
            patientList.setMaxHeight(Double.MAX_VALUE);
            VBox.setVgrow(patientList, Priority.ALWAYS);

            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                List<String> filtered = pacjenci.stream()
                        .filter(patient -> {
                            String[] searchParts = newVal.trim().split(" ");
                            boolean matches = true;
                            for (String part : searchParts) {
                                matches &= patient.getImie().toLowerCase().contains(part.toLowerCase()) ||
                                        patient.getNazwisko().toLowerCase().contains(part.toLowerCase()) ||
                                        patient.getAdres().toLowerCase().contains(part.toLowerCase()) ||
                                        patient.getPesel().contains(part) ||
                                        patient.getTelefon().contains(part);
                            }
                            return matches;
                        })
                        .map(p -> "Imię: " + p.getImie() + "\n" +
                                "Nazwisko: " + p.getNazwisko() + "\n" +
                                "PESEL: " + p.getPesel() + "\n" +
                                "Data urodzenia: " + p.getDataUrodzenia() + "\n" +
                                "Adres: " + p.getAdres() + "\n" +
                                "Numer telefonu: " + p.getTelefon())
                        .collect(Collectors.toList());

                patientList.getItems().setAll(filtered);
            });

            VBox listBox = new VBox(15, searchField, patientList);
            listBox.setPadding(new Insets(20));
            listBox.setMaxHeight(Double.MAX_VALUE);
            VBox.setVgrow(listBox, Priority.ALWAYS); // 🔹 To sprawia, że cała lista się rozciąga
            centerContent.getChildren().add(listBox);
        });





        logoutBtn.setOnAction(e -> {
            primaryStage.setMaximized(false);
            LoginView.show(primaryStage);
        });
    }

    private static void stylPole(TextField field) {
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

    private static Button createMenuButton(String text) {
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
}
