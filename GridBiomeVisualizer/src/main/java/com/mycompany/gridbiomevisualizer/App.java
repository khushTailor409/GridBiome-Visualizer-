package com.mycompany.gridbiomevisualizer;

import java.util.Locale;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * JavaFX App
 */
public class App extends Application {
    private static final double PREVIEW_CELL_SIZE = 34;
    private static final int PREVIEW_SELECTED_ROW = 3;
    private static final int PREVIEW_SELECTED_COL = 6;

    private Scene scene;

    @Override
    public void start(Stage stage) {
        Label title = new Label("GridBiome Visualizer");
        title.getStyleClass().add("opening-title");
        Label introduction = new Label("Generate terrain, explore biomes, and simulate weather.");
        introduction.getStyleClass().add("lead");

        HBox steps = new HBox(24,
                createStep("1. Generate Terrain", "Draws a new 10 \u00d7 10 map of altitudes."),
                createStep("2. Simulate Weather", "Adds temperature and precipitation to every cell."),
                createStep("3. Select a cell", "Read its altitude, biome and weather in the side panel."));
        steps.setAlignment(Pos.CENTER);

        Button playButton = new Button("Play");

        playButton.setId("play");
        playButton.getStyleClass().add("big");
        playButton.setDefaultButton(true);
        playButton.setOnAction(e -> showMainInterface());

        VBox openingScreen = new VBox(20, title, introduction, createPreview(), steps, playButton);
        openingScreen.setAlignment(Pos.CENTER);
        openingScreen.setPadding(new Insets(24));

        scene = new Scene(openingScreen, 1100, 760);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setTitle("GridBiome Visualizer");
        stage.setMinWidth(1080);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    private StackPane createPreview() {
        int[][] altitudes = new TerrainGenerator().generate();
        GridPane grid = new GridPane();

        for (int row = 0; row < TerrainGenerator.GRID_SIZE; row++) {
            for (int col = 0; col < TerrainGenerator.GRID_SIZE; col++) {
                BiomeMapper.Biome biome = BiomeMapper.classify(altitudes[row][col]);
                Region cell = new Region();
                cell.setPrefSize(PREVIEW_CELL_SIZE, PREVIEW_CELL_SIZE);
                cell.getStyleClass().addAll("terrain-cell",
                        "biome-" + biome.name().toLowerCase(Locale.ROOT));
                if (row == PREVIEW_SELECTED_ROW && col == PREVIEW_SELECTED_COL) {
                    cell.getStyleClass().add("selected");
                }
                grid.add(cell, col, row);
            }
        }

        StackPane preview = new StackPane(grid);
        preview.getStyleClass().add("sunken");
        preview.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        preview.setMouseTransparent(true);
        return preview;
    }

    private VBox createStep(String name, String description) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("value");
        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);

        VBox step = new VBox(2, nameLabel, descriptionLabel);
        step.setPrefWidth(190);
        return step;
    }

    private void showMainInterface() {
        scene.setRoot(new TerrainGrid());
    }

    public static void main(String[] args) {
        launch();
    }

}
