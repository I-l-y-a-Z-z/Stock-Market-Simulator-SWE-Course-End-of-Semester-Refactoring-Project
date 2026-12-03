package com.stockmarketsimulator.presentation.javafx;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.application.SimulationSession;
import com.stockmarketsimulator.application.port.TickScheduler;
import com.stockmarketsimulator.domain.Account;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.image.PixelFormat;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;

class JavaFxSmokeTest {
  @BeforeAll
  static void startToolkit() throws Exception {
    var ready = new CountDownLatch(1);
    Platform.startup(
        () -> {
          Platform.setImplicitExit(false);
          ready.countDown();
        });
    assertTrue(ready.await(10, TimeUnit.SECONDS));
  }

  @AfterAll
  static void stopToolkit() {
    Platform.exit();
  }

  @Test
  void loginTradingAndShutdownWorkInARealScene() throws Exception {
    var finished = new CompletableFuture<Void>();
    Platform.runLater(
        () -> {
          Stage stage = new Stage();
          AtomicBoolean schedulerClosed = new AtomicBoolean();
          TickScheduler scheduler =
              new TickScheduler() {
                public void start(Runnable action, Duration period) {}

                public void close() {
                  schedulerClosed.set(true);
                }
              };
          var app =
              new JavaFxApplication(
                  (name, balance) ->
                      new SimulationSession(
                          new Account(name, balance),
                          SeededMarketFactory.create(),
                          a -> a.quote().buy(),
                          bound -> 0,
                          scheduler,
                          error -> {
                            throw new AssertionError(error);
                          }));
          try {
            app.start(stage);
            ((Button) stage.getScene().lookup("#start-session")).fire();
            assertFalse(((Label) stage.getScene().lookup("#login-error")).getText().isBlank());
            ((TextField) stage.getScene().lookup("#username")).setText("Demo investor");
            ((TextField) stage.getScene().lookup("#balance")).setText("10000");
            ((Button) stage.getScene().lookup("#start-session")).fire();
            TableView<?> assets = (TableView<?>) stage.getScene().lookup("#market-table");
            assertEquals(24, assets.getItems().size());
            assets.getSelectionModel().selectFirst();
            ((TextField) stage.getScene().lookup("#quantity")).setText("-1");
            ((Button) stage.getScene().lookup("#buy")).fire();
            assertEquals("10000.00", ((Label) stage.getScene().lookup("#balance-label")).getText());
            assertTrue(stage.getScene().lookup("#status").getStyleClass().contains("error"));
            ((TextField) stage.getScene().lookup("#quantity")).setText("2");
            ((Button) stage.getScene().lookup("#buy")).fire();
            assertTrue(
                ((Label) stage.getScene().lookup("#status")).getText().contains("Bought 2 MSFT"));
            assertEquals("9528.50", ((Label) stage.getScene().lookup("#balance-label")).getText());
            stage.getScene().getRoot().applyCss();
            stage.getScene().getRoot().layout();
            var image = stage.getScene().snapshot(null);
            int width = (int) image.getWidth(), height = (int) image.getHeight();
            int[] pixels = new int[width * height];
            image
                .getPixelReader()
                .getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
            var output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            output.setRGB(0, 0, width, height, pixels, 0, width);
            Files.createDirectories(Path.of("target"));
            ImageIO.write(output, "png", Path.of("target/javafx-dashboard.png").toFile());
            ((Button) stage.getScene().lookup("#sell")).fire();
            assertEquals("9952.86", ((Label) stage.getScene().lookup("#balance-label")).getText());
            assets.getSelectionModel().select(16);
            assertTrue(
                ((Label) stage.getScene().lookup("#asset-details"))
                    .getText()
                    .contains("0.0566 per share every 10 ticks"));
            app.stop();
            assertTrue(schedulerClosed.get());
            finished.complete(null);
          } catch (Throwable error) {
            finished.completeExceptionally(error);
          } finally {
            app.stop();
            stage.close();
          }
        });
    finished.get(20, TimeUnit.SECONDS);
  }
}
