package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class AdminDashboardView {

    public static void show(Stage primaryStage, String email) {
        primaryStage.setTitle("Panel Administratora Przychodni");

        // Górny panel powitalny z przyciskiem wylogowania
        Label greetingLabel = new Label("Witaj adminie!");
        greetingLabel.setFont(new Font("Arial", 18));

        Label emailLabel = new Label("Zalogowany jako: " + email);
        emailLabel.setFont(new Font("Arial", 14));
        emailLabel.setStyle("-fx-text-fill: gray;");

        VBox textBox = new VBox(5, greetingLabel, emailLabel);

        Button logoutButton = new Button("Wyloguj się");
        logoutButton.setOnAction(e -> {
            // Przejście do ekranu logowania
            LoginView.show(primaryStage);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(10, textBox, spacer, logoutButton);
        topBar.setPadding(new Insets(15, 15, 0, 15));
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Zakładki
        TabPane tabPane = new TabPane();

        Tab usersTab = new Tab("Użytkownicy", createUsersTab());
        usersTab.setClosable(false);

        Tab appointmentsTab = new Tab("Wizyty", createAppointmentsTab());
        appointmentsTab.setClosable(false);

        Tab statsTab = new Tab("Statystyki", createStatsTab());
        statsTab.setClosable(false);

        Tab logsTab = new Tab("Logi systemowe", createLogsTab());
        logsTab.setClosable(false);

        tabPane.getTabs().addAll(usersTab, appointmentsTab, statsTab, logsTab);

        VBox mainLayout = new VBox(10, topBar, tabPane);
        mainLayout.setPadding(new Insets(10));

        Scene scene = new Scene(mainLayout, 1000, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private static VBox createUsersTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Lista użytkowników");
        title.setFont(new Font("Arial", 20));

        TableView<String> usersTable = new TableView<>();
        usersTable.setPrefHeight(400);
        usersTable.setPlaceholder(new Label("Brak danych użytkowników."));

        Button addBtn = new Button("Dodaj");
        Button editBtn = new Button("Edytuj");
        Button deleteBtn = new Button("Usuń");

        HBox buttons = new HBox(10, addBtn, editBtn, deleteBtn);
        buttons.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, usersTable, buttons);
        return layout;
    }

    private static VBox createAppointmentsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Zarządzanie wizytami");
        title.setFont(new Font("Arial", 20));

        TableView<String> appointmentsTable = new TableView<>();
        appointmentsTable.setPrefHeight(400);
        appointmentsTable.setPlaceholder(new Label("Brak zaplanowanych wizyt."));

        Button addBtn = new Button("Dodaj wizytę");
        Button editBtn = new Button("Edytuj");
        Button deleteBtn = new Button("Usuń");

        HBox buttons = new HBox(10, addBtn, editBtn, deleteBtn);
        buttons.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(title, appointmentsTable, buttons);
        return layout;
    }

    private static VBox createStatsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Statystyki");
        title.setFont(new Font("Arial", 20));

        Label placeholder = new Label("Wkrótce pojawią się tutaj wykresy i dane statystyczne.");
        placeholder.setStyle("-fx-text-fill: gray;");

        layout.getChildren().addAll(title, placeholder);
        return layout;
    }

    private static VBox createLogsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("Logi systemowe");
        title.setFont(new Font("Arial", 20));

        ListView<String> logsList = new ListView<>();
        logsList.setPrefHeight(400);
        logsList.getItems().addAll("[Przykładowy log 1]", "[Przykładowy log 2]");

        layout.getChildren().addAll(title, logsList);
        return layout;
    }
}
