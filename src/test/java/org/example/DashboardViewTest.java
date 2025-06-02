package org.example;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class DashboardViewTest {

    @Test
    public void testShowMethodAndButtonClicks() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        Platform.startup(() -> {
            try {
                Stage stage = new Stage();
                DashboardView.show(stage, "TestUser");

                // Sprawdzenie, czy przycisk patientsBtn nie jest nullem
                try {
                    Field btnField = DashboardView.class.getDeclaredField("patientsBtn");
                    btnField.setAccessible(true);
                    Button patientsBtn = (Button) btnField.get(null);

                    assertNotNull(patientsBtn, "Przycisk Pacjenci powinien istnieć");

                    // Symulacja kliknięcia
                    Platform.runLater(() -> {
                        try {
                            patientsBtn.fireEvent(new MouseEvent(
                                    MouseEvent.MOUSE_CLICKED,
                                    0, 0, 0, 0,
                                    javafx.scene.input.MouseButton.PRIMARY,
                                    1, true, true, true, true,
                                    true, true, true, true, true, true,
                                    null
                            ));
                        } catch (Exception e) {
                            fail("Nie udało się wywołać kliknięcia: " + e.getMessage());
                        }
                    });

                } catch (Exception ex) {
                    fail("Błąd przy dostępie do pola: " + ex.getMessage());
                }
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Platforma JavaFX nie wystartowała na czas");
    }
}