package com.mycompany.gridbiomevisualizer;

import java.lang.reflect.Field;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TerrainGridTest {
    private Stage stage;

    @BeforeAll
    public static void startJavaFxToolkit() throws Exception {
        java.util.concurrent.CountDownLatch started =
                new java.util.concurrent.CountDownLatch(1);

        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                started.countDown();
            });
        } catch (IllegalStateException alreadyStarted) {
            Platform.runLater(() -> {
                Platform.setImplicitExit(false);
                started.countDown();
            });
        }

        assertTrue(started.await(15, TimeUnit.SECONDS));
    }

    @AfterAll
    public static void stopJavaFxToolkit() {
        Platform.exit();
    }

    @BeforeEach
    public void createApplicationWindow() throws Exception {
        stage = onFxThread(() -> {
            Stage testStage = new Stage();
            App app = new App();
            app.start(testStage);
            return testStage;
        });
    }

    @AfterEach
    public void closeApplicationWindow() throws Exception {
        onFxThread(() -> {
            if (stage != null) {
                stage.close();
            }
            return null;
        });
    }

    @Test
    public void appStartupShowsOpeningScreenAndPlayButton() throws Exception {
        onFxThread(() -> {
            Scene scene = stage.getScene();
            assertNotNull(scene);
            assertEquals("GridBiome Visualizer", stage.getTitle());

            scene.getRoot().applyCss();
            assertNotNull(scene.lookup("#play"));
            assertNotNull(findLabel(scene.getRoot(), "GridBiome Visualizer"));
            return null;
        });
    }

    @Test
    public void playShowsMainInterfaceAndRequiredAreas() throws Exception {
        onFxThread(() -> {
            Scene scene = openMainInterface();
            TerrainGrid grid = (TerrainGrid) scene.getRoot();

            Button generateButton = (Button) scene.lookup("#generate");
            Button weatherButton = (Button) scene.lookup("#simulate-weather");
            RadioButton terrainView =
                    (RadioButton) scene.lookup("#terrain-view");
            RadioButton weatherView =
                    (RadioButton) scene.lookup("#weather-view");

            assertNotNull(generateButton);
            assertNotNull(weatherButton);
            assertNotNull(terrainView);
            assertNotNull(weatherView);
            assertFalse(generateButton.isDisabled());
            assertTrue(weatherButton.isDisabled());
            assertFalse(terrainView.isDisabled());
            assertTrue(weatherView.isDisabled());

            assertNotNull(scene.lookup("#info-position"));
            assertNotNull(scene.lookup("#info-altitude"));
            assertNotNull(scene.lookup("#info-biome"));
            assertNotNull(scene.lookup("#info-weather"));
            assertNotNull(scene.lookup("#status"));

            // The application uses these exact captions and separate
            // name/value labels in its statistics panel.
            assertNotNull(findLabel(grid, "Legend: altitude"));
            assertNotNull(findLabel(grid, "Terrain statistics"));
            assertNotNull(findLabel(grid, "Average altitude"));
            assertNotNull(findLabel(grid, "Highest cell"));
            assertNotNull(findLabel(grid, "Lowest cell"));

            Button firstCell = (Button) scene.lookup("#cell-0-0");
            assertNotNull(firstCell);
            assertTrue(firstCell.getParent() instanceof Pane);
            assertEquals(100, countCellButtons((Pane) firstCell.getParent()));

            return null;
        });
    }

    @Test
    public void cornerEdgeAndCenterSelectionShowsMatchingCellInformation()
            throws Exception {
        Scene scene = onFxThread(() -> {
            Scene currentScene = openMainInterface();
            ((Button) currentScene.lookup("#generate")).fire();
            return currentScene;
        });

        waitForTerrainGeneration(scene);

        onFxThread(() -> {
            TerrainGrid grid = (TerrainGrid) scene.getRoot();
            int[][] altitudes = getAltitudes(grid);
            int[][] locations = {
                {0, 0}, {0, 9}, {9, 0}, {9, 9},
                {0, 5}, {5, 0}, {9, 5}, {5, 9}, {5, 5}
            };

            Label position = (Label) scene.lookup("#info-position");
            Label altitudeLabel = (Label) scene.lookup("#info-altitude");
            Label biomeLabel = (Label) scene.lookup("#info-biome");
            assertNotNull(position);
            assertNotNull(altitudeLabel);
            assertNotNull(biomeLabel);

            for (int[] location : locations) {
                int row = location[0];
                int col = location[1];
                Button cell = (Button) scene.lookup(
                        "#cell-" + row + "-" + col);

                assertNotNull(cell);
                int expectedAltitude = altitudes[row][col];
                cell.fire();

                // The application displays the row/column label separately
                // from the numeric altitude and biome values.
                assertEquals(
                        "Row " + (row + 1) + ", column " + (col + 1),
                        position.getText());
                assertEquals(String.valueOf(expectedAltitude),
                        altitudeLabel.getText());
                assertEquals(
                        BiomeMapper.classify(expectedAltitude).getDisplayName(),
                        biomeLabel.getText());
            }

            return null;
        });
    }

    @Test
    public void regenerationAfterWeatherClearsOldWeatherAndStatistics()
            throws Exception {
        Scene scene = onFxThread(() -> {
            Scene currentScene = openMainInterface();
            ((Button) currentScene.lookup("#generate")).fire();
            return currentScene;
        });

        waitForTerrainGeneration(scene);

        onFxThread(() -> {
            TerrainGrid grid = (TerrainGrid) scene.getRoot();
            ((Button) scene.lookup("#simulate-weather")).fire();
            ((Button) scene.lookup("#cell-0-0")).fire();

            Label selectedTemperature = getLabelField(grid, "temperatureLabel");
            assertNotNull(selectedTemperature);
            assertNotEquals("Not simulated", selectedTemperature.getText());

            assertNotNull(findLabel(grid, "Weather statistics"));
            assertNotNull(findLabel(grid, "Average temperature"));
            assertNotNull(findLabel(grid, "Temperature range"));
            assertNotNull(findLabel(grid, "Average precipitation"));

            Label averageTemperatureValue =
                    findValueBesideLabel(grid, "Average temperature");
            assertNotNull(averageTemperatureValue);
            assertNotEquals("--", averageTemperatureValue.getText());

            Label counts = findLabelStartingWith(grid, "Clear ");
            assertNotNull(counts);

            ((Button) scene.lookup("#generate")).fire();
            RadioButton weatherView =
                    (RadioButton) scene.lookup("#weather-view");
            assertTrue(weatherView.isDisabled());
            assertFalse(weatherView.isSelected());
            return null;
        });

        waitForTerrainGeneration(scene);

        onFxThread(() -> {
            TerrainGrid grid = (TerrainGrid) scene.getRoot();
            Label selectedTemperature = getLabelField(grid, "temperatureLabel");

            // Selecting a cell on the newly generated terrain must no longer
            // show weather from the previous terrain.
            ((Button) scene.lookup("#cell-0-0")).fire();
            assertEquals("Not simulated", selectedTemperature.getText());
            assertNotNull(findLabel(grid, "Terrain statistics"));
            assertNotNull(findLabel(grid, "Average altitude"));
            return null;
        });
    }

    @Test
    public void weatherButtonBeforeTerrainGenerationIsSafe() throws Exception {
        onFxThread(() -> {
            Scene scene = openMainInterface();
            Button weatherButton =
                    (Button) scene.lookup("#simulate-weather");
            Label status = (Label) scene.lookup("#status");

            assertTrue(weatherButton.isDisabled());
            String originalStatus = status.getText();
            assertTrue(originalStatus.startsWith("No terrain generated."));
            weatherButton.fire();

            assertTrue(weatherButton.isDisabled());
            assertEquals(originalStatus, status.getText());
            return null;
        });
    }

    @Test
    public void repeatedGenerationWeatherAndSelectionRemainStable()
            throws Exception {
        Scene scene = onFxThread(this::openMainInterface);

        for (int cycle = 0; cycle < 5; cycle++) {
            onFxThread(() -> {
                ((Button) scene.lookup("#generate")).fire();
                return null;
            });
            waitForTerrainGeneration(scene);

            onFxThread(() -> {
                TerrainGrid grid = (TerrainGrid) scene.getRoot();
                Label selectedTemperature =
                        getLabelField(grid, "temperatureLabel");

                ((Button) scene.lookup("#simulate-weather")).fire();
                ((Button) scene.lookup("#cell-5-5")).fire();
                assertNotEquals("Not simulated", selectedTemperature.getText());
                assertNotEquals("--", selectedTemperature.getText());
                assertNotNull(findLabel(grid, "Weather statistics"));

                ((Button) scene.lookup("#generate")).fire();
                assertTrue(((RadioButton) scene.lookup("#weather-view")).isDisabled());
                return null;
            });

            waitForTerrainGeneration(scene);

            onFxThread(() -> {
                TerrainGrid grid = (TerrainGrid) scene.getRoot();
                Label selectedTemperature =
                        getLabelField(grid, "temperatureLabel");

                ((Button) scene.lookup("#cell-5-5")).fire();
                assertEquals("Not simulated", selectedTemperature.getText());
                assertNotNull(findLabel(grid, "Terrain statistics"));
                return null;
            });
        }

        onFxThread(() -> {
            assertTrue(((Button) scene.lookup("#generate")).isVisible());
            assertTrue(((Button) scene.lookup("#simulate-weather")).isVisible());
            return null;
        });
    }

    private Scene openMainInterface() {
        Scene scene = stage.getScene();
        scene.getRoot().applyCss();
        Button playButton = (Button) scene.lookup("#play");
        assertNotNull(playButton);
        playButton.fire();
        scene.getRoot().applyCss();
        assertTrue(scene.getRoot() instanceof TerrainGrid);
        return scene;
    }

    /**
     * Waits outside the JavaFX application thread so the terrain reveal
     * animation can continue running. The weather button is enabled when
     * the animation has finished.
     */
    private void waitForTerrainGeneration(Scene scene) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);

        while (System.nanoTime() < deadline) {
            boolean ready = onFxThread(() -> {
                Button weatherButton =
                        (Button) scene.lookup("#simulate-weather");
                return weatherButton != null && !weatherButton.isDisabled();
            });

            if (ready) {
                return;
            }

            Thread.sleep(50);
        }

        fail("Terrain generation animation did not finish within 10 seconds.");
    }

    private static int countCellButtons(Pane pane) {
        return (int) pane.getChildren().stream()
                .filter(node -> node instanceof Button)
                .filter(node -> node.getId() != null
                        && node.getId().startsWith("cell-"))
                .count();
    }

    private static int[][] getAltitudes(TerrainGrid grid) throws Exception {
        Field field = TerrainGrid.class.getDeclaredField("altitudes");
        field.setAccessible(true);
        return (int[][]) field.get(grid);
    }

    private static Label getLabelField(TerrainGrid grid, String fieldName)
            throws Exception {
        Field field = TerrainGrid.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (Label) field.get(grid);
    }

    private static Label findLabel(Node node, String exactText) {
        if (node instanceof Label
                && exactText.equals(((Label) node).getText())) {
            return (Label) node;
        }

        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                Label found = findLabel(child, exactText);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    private static Label findLabelStartingWith(Node node, String prefix) {
        if (node instanceof Label
                && ((Label) node).getText() != null
                && ((Label) node).getText().startsWith(prefix)) {
            return (Label) node;
        }

        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                Label found = findLabelStartingWith(child, prefix);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    private static Label findValueBesideLabel(Node root, String labelText) {
        Label name = findLabel(root, labelText);
        if (name == null || !(name.getParent() instanceof HBox)) {
            return null;
        }

        HBox row = (HBox) name.getParent();
        for (Node child : row.getChildren()) {
            if (child instanceof Label && child != name) {
                return (Label) child;
            }
        }
        return null;
    }

    private static <T> T onFxThread(Callable<T> action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            return action.call();
        }

        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(15, TimeUnit.SECONDS);
    }
}
