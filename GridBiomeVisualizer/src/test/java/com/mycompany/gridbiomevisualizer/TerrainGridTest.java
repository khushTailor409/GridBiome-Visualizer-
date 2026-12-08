package com.mycompany.gridbiomevisualizer;

import java.lang.reflect.Field;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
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
        CountDownLatch started = new CountDownLatch(1);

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

            assertNotNull(scene.lookup("#info-position"));
            assertNotNull(scene.lookup("#info-altitude"));
            assertNotNull(scene.lookup("#info-biome"));
            assertNotNull(scene.lookup("#info-weather"));
            assertNotNull(scene.lookup("#status"));

            assertNotNull(findLabel(grid, "Terrain legend (altitude)"));

            assertNotNull(findLabelStartingWith(grid, "Average temperature:"));
            assertNotNull(findLabelStartingWith(grid, "Temperature range:"));
            assertNotNull(findLabelStartingWith(grid, "Average precipitation:"));
            assertNotNull(findLabelStartingWith(grid, "Cells counted:"));
            assertNotNull(findLabelStartingWith(grid, "Conditions:"));
            Button firstCell = (Button) scene.lookup("#cell-0-0");
            assertNotNull(firstCell);
            assertTrue(firstCell.getParent() instanceof Pane);
            assertEquals(100,
                    ((Pane) firstCell.getParent()).getChildren().size());

            return null;
        });
    }

    @Test
    public void cornerEdgeAndCenterSelectionShowsMatchingCellInformation()
            throws Exception {

        onFxThread(() -> {
            Scene scene = openMainInterface();
            ((Button) scene.lookup("#generate")).fire();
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

                assertEquals(
                        "Position: " + (row + 1) + ", " + (col + 1),
                        position.getText());

                assertEquals(
                        "Altitude: " + expectedAltitude,
                        altitudeLabel.getText());

                assertEquals(
                        "Biome: " + BiomeMapper.classify(expectedAltitude)
                                .getDisplayName(),
                        biomeLabel.getText());
            }

            return null;
        });
    }

    @Test
    public void regenerationAfterWeatherClearsOldWeatherAndStatistics()
            throws Exception {
        onFxThread(() -> {
            Scene scene = openMainInterface();
            Button generateButton = (Button) scene.lookup("#generate");
            Button weatherButton = (Button) scene.lookup("#simulate-weather");
            generateButton.fire();
            weatherButton.fire();
            TerrainGrid grid = (TerrainGrid) scene.getRoot();

            ((Button) scene.lookup("#cell-0-0")).fire();
            Label totalCells =
                    findLabelStartingWith(grid, "Cells counted:");
            Label temperature =
                    findLabelStartingWith(grid, "Temperature:");
            Label averageTemperature =
                    findLabelStartingWith(grid, "Average temperature:");
            assertNotNull(totalCells);
            assertNotNull(temperature);
            assertNotNull(averageTemperature);
            assertEquals("Cells counted: 100", totalCells.getText());
            assertNotEquals("Temperature: --", temperature.getText());
            generateButton.fire();
            RadioButton weatherView =
                    (RadioButton) scene.lookup("#weather-view");
            assertTrue(weatherView.isDisabled());
            assertEquals("Temperature: --", temperature.getText());
            assertEquals("Cells counted: --", totalCells.getText());
            assertEquals(
                    "Average temperature: --",
                    averageTemperature.getText());
            return null;
        });
    }

    @Test
    public void weatherButtonBeforeTerrainGenerationIsSafe()
            throws Exception {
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

        onFxThread(() -> {
            Scene scene = openMainInterface();
            Button generateButton = (Button) scene.lookup("#generate");
            Button weatherButton = (Button) scene.lookup("#simulate-weather");
            TerrainGrid grid = (TerrainGrid) scene.getRoot();

            Label temperature =
                    findLabelStartingWith(grid, "Temperature:");
            assertNotNull(temperature);

            for (int cycle = 0; cycle < 5; cycle++) {
                generateButton.fire();
                weatherButton.fire();

                Button cell = (Button) scene.lookup("#cell-5-5");
                assertNotNull(cell);

                cell.fire();

                assertNotEquals("Temperature: --", temperature.getText());

                generateButton.fire();
                assertEquals("Temperature: --", temperature.getText());
                assertEquals("Cells counted: --",
                        findLabelStartingWith(grid, "Cells counted:").getText());
            }
            
            assertTrue(generateButton.isVisible());
            assertTrue(weatherButton.isVisible());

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

    private static int[][] getAltitudes(TerrainGrid grid) throws Exception {
        Field field = TerrainGrid.class.getDeclaredField("altitudes");
        field.setAccessible(true);
        return (int[][]) field.get(grid);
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

    private static <T> T onFxThread(Callable<T> action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            return action.call();
        }

        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(15, TimeUnit.SECONDS);
    }
}
