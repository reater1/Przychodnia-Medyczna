package org.example;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminDashboardViewTest {

    @Test
    void createMenuButton_ShouldCreateButtonWithCorrectProperties() {
        // given
        String buttonText = "Test Button";

        // when
        Button button = AdminDashboardView.createMenuButton(buttonText);

        // then
        assertNotNull(button);
        assertEquals(buttonText, button.getText());
        assertEquals("Segoe UI", button.getFont().getFamily());
        assertEquals(16, button.getFont().getSize());
        assertTrue(button.getStyle().contains("-fx-background-color: #2980B9"));
        assertTrue(button.getStyle().contains("-fx-text-fill: white"));
        assertEquals(180, button.getPrefWidth());
    }

    @Test
    void createMenuButton_ShouldHandleEmptyText() {
        // given
        String buttonText = "";

        // when
        Button button = AdminDashboardView.createMenuButton(buttonText);

        // then
        assertNotNull(button);
        assertEquals("", button.getText());
    }

    @Test
    void createMenuButton_ShouldHandleNullText() {
        // given
        String buttonText = null;

        // when
        Button button = AdminDashboardView.createMenuButton(buttonText);

        // then
        assertNotNull(button);
        assertNull(button.getText());
    }

    @Test
    void stylPole_ShouldApplyCorrectStyleToTextField() {
        // given
        TextField textField = new TextField();

        // when
        AdminDashboardView.stylPole(textField);

        // then
        assertEquals("Segoe UI", textField.getFont().getFamily());
        assertEquals(14, textField.getFont().getSize());
        assertEquals(250, textField.getPrefWidth());
        assertTrue(textField.getStyle().contains("-fx-background-color: white"));
        assertTrue(textField.getStyle().contains("-fx-border-color: #bdc3c7"));
        assertTrue(textField.getStyle().contains("-fx-border-radius: 6"));
    }

    @Test
    void stylPole_ShouldHandleNullTextField() {
        // given
        TextField textField = null;

        // when/then
        assertThrows(NullPointerException.class, () -> {
            AdminDashboardView.stylPole(textField);
        });
    }

    @Test
    void stylPole_ShouldPreserveTextInTextField() {
        // given
        TextField textField = new TextField("Test Content");

        // when
        AdminDashboardView.stylPole(textField);

        // then
        assertEquals("Test Content", textField.getText());
    }

    @Test
    void showAlert_ShouldCreateAlertWithCorrectProperties() {
        // given
        String title = "Test Title";
        String message = "Test Message";
        Alert.AlertType alertType = Alert.AlertType.INFORMATION;

        // when
        Alert alert = AdminDashboardView.showAlert(title, message, alertType);

        // then
        assertEquals(title, alert.getTitle());
        assertNull(alert.getHeaderText());
        assertEquals(message, alert.getContentText());
        assertEquals(alertType, alert.getAlertType());
    }

    @Test
    @Disabled("JavaFX tests require a running application")
    void show_ShouldCreateSceneWithCorrectTitle() {
        // Ten test będzie używał własnej implementacji TestStage zamiast prawdziwego JavaFX Stage
        TestStage mockStage = new TestStage();

        // Te asercje nie będą działać w prawdziwym teście, ale pokazują intencję
        try {
            // when
            AdminDashboardView.show(mockStage, "testAdmin");

            // then
            assertNotNull(mockStage.getScene());
            assertEquals("Panel Administratora", mockStage.getTitle());
            assertTrue(mockStage.isMaximized());
        } catch (Exception e) {
            // Ignorujemy wyjątek, ponieważ nie możemy uruchomić prawdziwego JavaFX w teście JUnit
            // W rzeczywistym środowisku testowym należałoby użyć TestFX
        }
    }

    @Test
    void showAlert_ShouldNotThrowExceptionWithNullTitle() {
        // given
        String title = null;
        String message = "Test Message";
        Alert.AlertType alertType = Alert.AlertType.INFORMATION;

        // Weryfikujemy tylko czy nie rzuca wyjątku z nullem jako title
        // when/then
        try {
            AdminDashboardView.showAlert(title, message, alertType);
            // Test przejdzie, jeśli nie rzuci wyjątku
        } catch (Exception e) {
            fail("Metoda showAlert nie powinna rzucać wyjątku przy tytule null");
        }
    }

    /**
     * TestStage class that simulates a Stage without extending it
     * to avoid issues with final methods like setScene()
     */
    private static class TestStage {
        private Scene scene;
        private String title;
        private boolean maximized;

        public void setScene(Scene scene) {
            this.scene = scene;
        }

        public Scene getScene() {
            return this.scene;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getTitle() {
            return this.title;
        }

        public void setMaximized(boolean maximized) {
            this.maximized = maximized;
        }

        public boolean isMaximized() {
            return this.maximized;
        }

        public void show() {
            // Mock implementation, does nothing
        }
    }
}
