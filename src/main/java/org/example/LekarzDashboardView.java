package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LekarzDashboardView {

    public static void show(Stage primaryStage, String email) {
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

        Tab visitsTab = new Tab("Moje wizyty", createVisitsTab());
        visitsTab.setClosable(false);

        Tab patientsTab = new Tab("Pacjenci", createPatientsTab());
        patientsTab.setClosable(false);

        Tab messagesTab = new Tab("Wiadomości", createMessagesTab());
        messagesTab.setClosable(false);

        Tab statsTab = new Tab("Statystyki", createStatsTab());
        statsTab.setClosable(false);

        tabPane.getTabs().addAll(visitsTab, patientsTab, messagesTab, statsTab);

        VBox mainLayout = new VBox(10, topBar, tabPane);
        mainLayout.setPadding(new Insets(10));

        Scene scene = new Scene(mainLayout, 1000, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private static VBox createVisitsTab() {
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

    private static VBox createPatientsTab() {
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

    private static VBox createMessagesTab() {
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

    private static VBox createStatsTab() {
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
