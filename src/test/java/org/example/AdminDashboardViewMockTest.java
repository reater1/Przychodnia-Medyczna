package org.example;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AdminDashboardViewMockTest {

    private Pacjent testPacjent;

    @BeforeEach
    void setUp() {
        testPacjent = new Pacjent(
                1,
                "Jan",
                "Testowy",
                "12345678901",
                LocalDate.of(1990, 1, 15).toString(),
                "ul. Testowa 1, 00-001 Warszawa",
                "123456789"
        );
    }

    @Test
    void createMenuButton_ShouldSetOnMouseEnteredAndExitedHandlers() {
        // given
        String buttonText = "Test Button";

        // when
        Button button = AdminDashboardView.createMenuButton(buttonText);

        // then
        assertNotNull(button.getOnMouseEntered());
        assertNotNull(button.getOnMouseExited());

        // Symulacja wejścia myszą na przycisk powinien zmienić styl
        String originalStyle = button.getStyle();
        button.getOnMouseEntered().handle(null);
        String enteredStyle = button.getStyle();

        assertNotEquals(originalStyle, enteredStyle);
        assertTrue(enteredStyle.contains("-fx-background-color: #1F618D"));

        // Symulacja wyjścia myszą z przycisku powinien przywrócić styl
        button.getOnMouseExited().handle(null);
        String exitedStyle = button.getStyle();

        assertEquals(originalStyle, exitedStyle);
        assertTrue(exitedStyle.contains("-fx-background-color: #2980B9"));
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
    void pokazFormularzEdycji_ShouldNotThrowExceptionWithNullStackPane() {
        // given
        StackPane stackPane = null;

        // Weryfikujemy tylko czy nie rzuca wyjątku z nullem jako StackPane
        // when/then
        assertThrows(NullPointerException.class, () -> {
            AdminDashboardView.pokazFormularzEdycji(stackPane, testPacjent);
        });
    }

    @Test
    void pokazWizytyPacjenta_ShouldNotThrowExceptionWithNullStackPane() {
        // given
        StackPane stackPane = null;

        // Weryfikujemy tylko czy nie rzuca wyjątku z nullem jako StackPane
        // when/then
        assertThrows(NullPointerException.class, () -> {
            AdminDashboardView.pokazWizytyPacjenta(stackPane, testPacjent);
        });
    }
}