package com.mycompany.gridbiomevisualizer;

import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * JavaFX TerrainGrid
 */
public class TerrainGrid extends BorderPane {
    private static final int GRID_SIZE = TerrainGenerator.GRID_SIZE;
    private static final double RULER_SIZE = 26;
    private static final String EMPTY_VALUE = "--";

    private final Button[][] cells = new Button[GRID_SIZE][GRID_SIZE];
    private final Label[] columnRulers = new Label[GRID_SIZE];
    private final Label[] rowRulers = new Label[GRID_SIZE];
    private final Map<String, Image> textureCache = new HashMap<>();

    private final Button generateButton = new Button("Generate Terrain");
    private final Button weatherButton = new Button("Simulate Weather");
    private final Slider weatherIntensitySlider = new Slider(0, 100, 50);
    private final Label weatherIntensityLabel = new Label("50%");
    private final RadioButton terrainView = new RadioButton("Terrain");
    private final RadioButton weatherView = new RadioButton("Weather");

    private final Label viewName = new Label();
    private final Label viewDescription = new Label();
    private final VBox emptyNote = new VBox(4);

    private final Label legendCaption = new Label("Legend: altitude");
    private final FlowPane legendItems = new FlowPane(16, 8);

    private final Label selectedHint = new Label();
    private final VBox selectedRows = new VBox(8);
    private final Label positionLabel = new Label(EMPTY_VALUE);
    private final Label altitudeLabel = new Label(EMPTY_VALUE);
    private final Label biomeLabel = new Label(EMPTY_VALUE);
    private final Label temperatureLabel = new Label(EMPTY_VALUE);
    private final Label precipitationLabel = new Label(EMPTY_VALUE);
    private final Label weatherLabel = new Label(EMPTY_VALUE);

    private final Label statisticsCaption = new Label("Terrain statistics");
    private final Label[] statisticNames = {new Label(), new Label(), new Label()};
    private final Label[] statisticValues = {new Label(), new Label(), new Label()};
    private final GridPane statisticsBar = new GridPane();
    private final Label statisticsCounts = new Label();

    private final Label statusLabel = new Label("No terrain generated. Choose Generate Terrain to begin.");

    private final TerrainGenerator generator = new TerrainGenerator();
    private final Random weatherRandom = new Random();
    private long weatherSeed = weatherRandom.nextLong();
    private int[][] altitudes;
    private WeatherSimulator.WeatherData[][] weatherData;
    private int selectedRow = -1;
    private int selectedCol = -1;

    public TerrainGrid() {
        setTop(createToolBar());

        VBox leftColumn = new VBox(8, createViewCaption(), createGridArea(),
                groupBox(legendCaption, legendItems));
        leftColumn.setPrefWidth(480);
        leftColumn.setMinWidth(380);
        leftColumn.setMaxWidth(640);

        VBox rightColumn = new VBox(8, createSelectedCellGroup(), createStatisticsGroup());
        rightColumn.setPrefWidth(460);
        rightColumn.setMinWidth(380);

        HBox content = new HBox(16, leftColumn, rightColumn);
        content.setPadding(new Insets(16, 16, 8, 16));
        HBox.setHgrow(leftColumn, Priority.ALWAYS);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);
        setCenter(content);

        statusLabel.setId("status");
        statusLabel.getStyleClass().add("status-line");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        setBottom(statusLabel);
        BorderPane.setMargin(statusLabel, new Insets(0, 16, 16, 16));

        refreshView();
    }

    private HBox createToolBar() {
        Label title = new Label("GridBiome Visualizer");
        title.getStyleClass().add("main-title");
        title.setMinWidth(Region.USE_PREF_SIZE);

        generateButton.setId("generate");
        generateButton.setMinWidth(Region.USE_PREF_SIZE);
        generateButton.setOnAction(event -> generateTerrain());

        weatherButton.setId("simulate-weather");
        weatherButton.setMinWidth(Region.USE_PREF_SIZE);
        weatherButton.setDisable(true);
        weatherButton.setOnAction(event -> simulateWeather());

        weatherIntensitySlider.setId("weather-intensity");
        weatherIntensitySlider.setPrefWidth(120);
        weatherIntensitySlider.setBlockIncrement(5);
        weatherIntensitySlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            int intensity = (int) Math.round(newValue.doubleValue());
            weatherIntensityLabel.setText(intensity + "%");
            if (altitudes != null && intensity != Math.round(oldValue.doubleValue())) {
                updateWeather();
            }
        });
        weatherIntensityLabel.getStyleClass().addAll("readout", "value");
        weatherIntensityLabel.setStyle("-fx-min-width: 52;");
        HBox intensityRow = new HBox(12, weatherIntensitySlider, weatherIntensityLabel);
        intensityRow.setAlignment(Pos.CENTER_LEFT);

        ToggleGroup viewGroup = new ToggleGroup();
        terrainView.setToggleGroup(viewGroup);
        weatherView.setToggleGroup(viewGroup);
        terrainView.setId("terrain-view");
        weatherView.setId("weather-view");
        terrainView.setMinWidth(Region.USE_PREF_SIZE);
        weatherView.setMinWidth(Region.USE_PREF_SIZE);
        terrainView.setSelected(true);
        weatherView.setDisable(true);
        terrainView.setOnAction(event -> refreshView());
        weatherView.setOnAction(event -> refreshView());
        HBox viewRow = new HBox(16, terrainView, weatherView);
        viewRow.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolBar = new HBox(title, spacer, generateButton, weatherButton,
                compactGroupBox(new Label("Weather intensity"), intensityRow),
                compactGroupBox(new Label("View"), viewRow));
        toolBar.getStyleClass().add("tool-bar-strip");
        return toolBar;
    }

    private HBox createViewCaption() {
        viewName.getStyleClass().add("value");
        viewName.setMinWidth(Region.USE_PREF_SIZE);
        return new HBox(4, viewName, viewDescription);
    }

    private Pane createGridArea() {
        Label emptyTitle = new Label("No terrain yet");
        emptyTitle.getStyleClass().addAll("lead", "value");
        emptyNote.getChildren().addAll(emptyTitle,
                new Label("Choose Generate Terrain to draw a 10 \u00d7 10 map."));
        emptyNote.getStyleClass().add("empty-note");
        emptyNote.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        emptyNote.setMouseTransparent(true);

        StackPane bezel = new StackPane(createGrid(), emptyNote);
        bezel.getStyleClass().add("sunken");

        Pane square = new Pane(bezel) {
            @Override
            public Orientation getContentBias() {
                return Orientation.HORIZONTAL;
            }

            @Override
            protected double computePrefWidth(double height) {
                return 480;
            }

            @Override
            protected double computePrefHeight(double width) {
                return width < 0 ? 480 : width;
            }

            @Override
            protected double computeMinWidth(double height) {
                return 300;
            }

            @Override
            protected double computeMinHeight(double width) {
                return 300;
            }

            @Override
            protected void layoutChildren() {
                double side = Math.min(getWidth(), getHeight());
                bezel.resizeRelocate(0, 0, side, side);
            }
        };
        return square;
    }

    private Pane createGrid() {
        Pane grid = new Pane() {

            @Override
            protected void layoutChildren() {
                double side = Math.max(0, Math.min(getWidth(), getHeight()) - RULER_SIZE);
                double cellSize = side / GRID_SIZE;
                double left = (getWidth() - side - RULER_SIZE) / 2;
                double top = (getHeight() - side - RULER_SIZE) / 2;
                for (int index = 0; index < GRID_SIZE; index++) {
                    columnRulers[index].resizeRelocate(
                            left + RULER_SIZE + index * cellSize, top,
                            cellSize, RULER_SIZE);
                    rowRulers[index].resizeRelocate(
                            left, top + RULER_SIZE + index * cellSize,
                            RULER_SIZE, cellSize);
                }
                for (int row = 0; row < GRID_SIZE; row++) {
                    for (int col = 0; col < GRID_SIZE; col++) {
                        cells[row][col].resizeRelocate(
                                left + RULER_SIZE + col * cellSize,
                                top + RULER_SIZE + row * cellSize,
                                cellSize, cellSize);
                    }
                }
            }
        };

        for (int index = 0; index < GRID_SIZE; index++) {
            columnRulers[index] = createRuler(index + 1);
            rowRulers[index] = createRuler(index + 1);
            grid.getChildren().addAll(columnRulers[index], rowRulers[index]);
        }

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                Button cell = new Button();

                cell.setManaged(false);
                cell.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                cell.setAlignment(Pos.CENTER);
                cell.setGraphicTextGap(0);
                cell.setText("");
                cell.setMinSize(0, 0);
                cell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                cell.setId("cell-" + row + "-" + col);
                cell.setAccessibleText("Row " + (row + 1) + ", column " + (col + 1) + ": no terrain");
                cell.getStyleClass().setAll("terrain-cell");

                final int cellRow = row;
                final int cellCol = col;

                cell.setOnAction(event -> selectCell(cellRow, cellCol));
                cells[row][col] = cell;
                grid.getChildren().add(cell);
            }
        }
        return grid;
    }

    private Label createRuler(int number) {
        Label ruler = new Label(String.valueOf(number));
        ruler.getStyleClass().add("ruler");
        ruler.setAlignment(Pos.CENTER);
        ruler.setManaged(false);
        return ruler;
    }

    private StackPane createSelectedCellGroup() {
        positionLabel.setId("info-position");
        altitudeLabel.setId("info-altitude");
        biomeLabel.setId("info-biome");
        weatherLabel.setId("info-weather");

        selectedHint.setWrapText(true);
        selectedRows.getChildren().addAll(
                readoutRow(new Label("Position"), positionLabel),
                readoutRow(new Label("Altitude"), altitudeLabel),
                readoutRow(new Label("Biome"), biomeLabel),
                readoutRow(new Label("Temperature"), temperatureLabel),
                readoutRow(new Label("Precipitation"), precipitationLabel),
                readoutRow(new Label("Weather"), weatherLabel));

        return groupBox(new Label("Selected cell"), selectedHint, selectedRows);
    }

    private StackPane createStatisticsGroup() {
        statisticsBar.getStyleClass().add("stat-bar");
        statisticsBar.setMinHeight(12);
        statisticsBar.setMaxWidth(Double.MAX_VALUE);
        RowConstraints barRow = new RowConstraints();
        barRow.setVgrow(Priority.ALWAYS);
        statisticsBar.getRowConstraints().add(barRow);

        statisticsCounts.getStyleClass().add("small");
        statisticsCounts.setWrapText(true);

        return groupBox(statisticsCaption,
                readoutRow(statisticNames[0], statisticValues[0]),
                readoutRow(statisticNames[1], statisticValues[1]),
                readoutRow(statisticNames[2], statisticValues[2]),
                statisticsBar, statisticsCounts);
    }

    private HBox readoutRow(Label name, Label value) {
        value.getStyleClass().addAll("readout", "value");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(8, name, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private StackPane groupBox(Label caption, Node... content) {
        VBox box = new VBox(content);
        box.getStyleClass().add("group");

        caption.getStyleClass().add("group-caption");
        caption.translateYProperty().bind(caption.heightProperty().divide(-2));

        StackPane holder = new StackPane(box, caption);
        StackPane.setAlignment(caption, Pos.TOP_LEFT);
        StackPane.setMargin(caption, new Insets(0, 0, 0, 12));
        holder.setPadding(new Insets(10, 0, 0, 0));
        return holder;
    }

    private StackPane compactGroupBox(Label caption, Node content) {
        StackPane holder = groupBox(caption, content);
        holder.getChildren().get(0).setStyle("-fx-padding: 10 12 8 12;");
        caption.getStyleClass().add("small");
        holder.setMinWidth(Region.USE_PREF_SIZE);
        return holder;
    }

    private boolean isShowingWeather() {
        return weatherView.isSelected() && weatherData != null;
    }

    private void selectCell(int row, int col) {
        if (altitudes == null) {
            statusLabel.setText("Generate terrain before selecting a cell.");
            return;
        }

        selectedRow = row;
        selectedCol = col;

        renderCells();
        updateInformation();

        statusLabel.setText(
                "Selected row " + (row + 1)
                        + ", column " + (col + 1) + "."
        );
    }

    private void addLegendItem(String name, String detail, String styleClass) {
        Region swatch = new Region();
        swatch.setMinSize(16, 16);
        swatch.setMaxSize(16, 16);
        swatch.getStyleClass().addAll("legend-swatch", styleClass);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("value");
        Label detailLabel = new Label(detail);
        detailLabel.getStyleClass().add("small");

        HBox item = new HBox(6, swatch, nameLabel, detailLabel);
        item.setAlignment(Pos.CENTER_LEFT);
        legendItems.getChildren().add(item);
    }

    private static String describeCondition(WeatherSimulator.Condition condition) {
        switch (condition) {
            case CLEAR:
                return "under 40% precipitation";
            case CLOUDY:
                return "40 to 59%, above 0 \u00b0C";
            case RAIN:
                return "60% or more, above 0 \u00b0C";
            case SNOW:
                return "40% or more, 0 \u00b0C or below";
            default:
                return "";
        }
    }

    private void updateLegend() {
        legendItems.getChildren().clear();
        if (isShowingWeather()) {
            legendCaption.setText("Legend: weather condition");
            for (WeatherSimulator.Condition condition : WeatherSimulator.Condition.values()) {
                addLegendItem(condition.getDisplayName(), describeCondition(condition),
                        "weather-" + condition.name().toLowerCase(Locale.ROOT));
            }
            return;
        }
        legendCaption.setText("Legend: altitude");
        for (BiomeMapper.Biome biome : BiomeMapper.Biome.values()) {
            addLegendItem(biome.getDisplayName(), biome.getRange().replace("-", " to "),
                    "biome-" + biome.name().toLowerCase(Locale.ROOT));
        }
    }

    private void updateViewCaption() {
        if (isShowingWeather()) {
            viewName.setText("Weather view.");
            viewDescription.setText("Each cell shows its biome under the simulated condition.");
        } else {
            viewName.setText("Terrain view.");
            viewDescription.setText("Each cell shows the biome for its altitude, from 0 to 100.");
        }
    }

    private boolean hasWeatherCell(int row, int col) {
        return weatherData != null && row >= 0 && row < weatherData.length
                && weatherData[row] != null && col >= 0
                && col < weatherData[row].length && weatherData[row][col] != null
                && weatherData[row][col].getCondition() != null;
    }


    private Image loadTexture(BiomeMapper.Biome biome, WeatherSimulator.Condition condition) {
        String name = biome.name().toLowerCase(Locale.ROOT);
        String weather = condition == WeatherSimulator.Condition.CLEAR
                ? "sunny" : condition.name().toLowerCase(Locale.ROOT);
        String extension = weather.equals("sunny") ? ".png" : ".gif";
        URL texture = getClass().getResource("/textures/" + name + "_" + weather + extension);
        if (texture == null) {
            texture = getClass().getResource("/textures/" + name + "_sunny.png");
        }
        if (texture == null) {
            System.err.println("Missing texture: /textures/" + name + "_sunny.png");
            return null;
        }
        return textureCache.computeIfAbsent(texture.toExternalForm(), Image::new);
    }

    private void showTexture(Button cell, Image image) {
        cell.setText("");
        cell.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        cell.setStyle("");
        if (image == null || image.isError()) {
            cell.setGraphic(null);
            return;
        }
        ImageView view;
        if (cell.getGraphic() instanceof ImageView) {
            view = (ImageView) cell.getGraphic();
        } else {
            view = new ImageView();
            view.setPreserveRatio(false);
            view.setSmooth(false);
            view.setMouseTransparent(true);
            view.fitWidthProperty().bind(Bindings.createDoubleBinding(() -> Math.max(0, cell.getWidth() - cell.getInsets().getLeft() - cell.getInsets().getRight()), cell.widthProperty(), cell.insetsProperty()));
            view.fitHeightProperty().bind(Bindings.createDoubleBinding(() -> Math.max(0, cell.getHeight() - cell.getInsets().getTop() - cell.getInsets().getBottom()), cell.heightProperty(), cell.insetsProperty()));
            cell.setGraphic(view);
        }
        if (view.getImage() != image) view.setImage(image);
    }

    private void renderCells() {
        emptyNote.setVisible(altitudes == null);
        if (altitudes == null) return;

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int altitude = altitudes[row][col];

                BiomeMapper.Biome biome = BiomeMapper.classify(altitude);
                String styleClass = "biome-" + biome.name().toLowerCase(Locale.ROOT);
                String description = "Row " + (row + 1) + ", column " + (col + 1)
                        + ": altitude " + altitude + ", " + biome.getDisplayName();
                WeatherSimulator.Condition condition = WeatherSimulator.Condition.CLEAR;
                if (weatherView.isSelected() && hasWeatherCell(row, col)) {
                    condition = weatherData[row][col].getCondition();
                    styleClass = "weather-" + condition.name().toLowerCase(Locale.ROOT);
                    description += ", " + condition.getDisplayName();
                }
                showTexture(cells[row][col], loadTexture(biome, condition));
                cells[row][col].setTooltip(null);
                cells[row][col].setAccessibleText(description);
                cells[row][col].getStyleClass().setAll("terrain-cell", styleClass);

                if (row == selectedRow && col == selectedCol) {
                    cells[row][col].getStyleClass().add("selected");
                }
            }
        }
    }

    private boolean hasSelectedCell() {
        return altitudes != null && selectedRow >= 0 && selectedCol >= 0
                && selectedRow < altitudes.length
                && altitudes[selectedRow] != null
                && selectedCol < altitudes[selectedRow].length
                && altitudes[selectedRow][selectedCol] >= 0
                && altitudes[selectedRow][selectedCol] <= 100;
    }

    private void updateInformation() {
        boolean selected = hasSelectedCell();
        selectedHint.setVisible(!selected);
        selectedHint.setManaged(!selected);
        selectedRows.setVisible(selected);
        selectedRows.setManaged(selected);

        if (!selected) {
            selectedHint.setText(altitudes == null
                    ? "Generate terrain, then select a cell to read its values."
                    : "Select a cell to read its values.");
            return;
        }

        int altitude = altitudes[selectedRow][selectedCol];
        positionLabel.setText("Row " + (selectedRow + 1) + ", column " + (selectedCol + 1));
        altitudeLabel.setText(String.valueOf(altitude));
        biomeLabel.setText(BiomeMapper.classify(altitude).getDisplayName());
        if (hasWeatherCell(selectedRow, selectedCol)) {
            WeatherSimulator.WeatherData data = weatherData[selectedRow][selectedCol];
            temperatureLabel.setText(String.format(Locale.ROOT,
                    "%.1f \u00b0C", data.getTemperature()));
            precipitationLabel.setText(String.format(Locale.ROOT,
                    "%.1f%%", data.getPrecipitation()));
            weatherLabel.setText(data.getCondition().getDisplayName());
        } else {
            temperatureLabel.setText("Not simulated");
            precipitationLabel.setText("Not simulated");
            weatherLabel.setText("Not simulated");
        }
    }

    private void simulateWeather() {
        weatherSeed = weatherRandom.nextLong();
        updateWeather();
    }

    private void updateWeather() {
        if (altitudes == null) {
            statusLabel.setText("Generate terrain before simulating weather.");
            return;
        }

        try {
            int intensity = (int) Math.round(weatherIntensitySlider.getValue());
            weatherData = new WeatherSimulator(new Random(weatherSeed)).simulate(altitudes, intensity);
            weatherView.setDisable(false);
            weatherView.setSelected(true);
            refreshView();
            statusLabel.setText("Weather simulated at " + intensity + "% intensity. Select a cell, or switch back to Terrain.");
        } catch (IllegalArgumentException exception) {
            weatherData = null;
            terrainView.setSelected(true);
            weatherView.setDisable(true);
            refreshView();
            statusLabel.setText("Weather could not be simulated: " + exception.getMessage());
        }
    }

    private void updateStatistics() {
        statisticsBar.getChildren().clear();
        statisticsBar.getColumnConstraints().clear();

        if (isShowingWeather()) {
            WeatherStatistics statistics = WeatherStatistics.calculate(weatherData);

            statisticsCaption.setText("Weather statistics");
            setStatistic(0, "Average temperature", String.format(Locale.ROOT,
                    "%.1f \u00b0C", statistics.getAverageTemperature()));
            setStatistic(1, "Temperature range", String.format(Locale.ROOT,
                    "%.1f to %.1f \u00b0C",
                    statistics.getMinimumTemperature(), statistics.getMaximumTemperature()));
            setStatistic(2, "Average precipitation", String.format(Locale.ROOT,
                    "%.1f%%", statistics.getAveragePrecipitation()));

            int total = statistics.getClearCount() + statistics.getCloudyCount()
                    + statistics.getRainCount() + statistics.getSnowCount();
            addBarSegment("weather-clear", statistics.getClearCount(), total);
            addBarSegment("weather-cloudy", statistics.getCloudyCount(), total);
            addBarSegment("weather-rain", statistics.getRainCount(), total);
            addBarSegment("weather-snow", statistics.getSnowCount(), total);
            statisticsCounts.setText(String.format(Locale.ROOT,
                    "Clear %d, Cloudy %d, Rain %d, Snow %d",
                    statistics.getClearCount(), statistics.getCloudyCount(),
                    statistics.getRainCount(), statistics.getSnowCount()));
            return;
        }

        statisticsCaption.setText("Terrain statistics");
        if (altitudes == null) {
            setStatistic(0, "Average altitude", EMPTY_VALUE);
            setStatistic(1, "Highest cell", EMPTY_VALUE);
            setStatistic(2, "Lowest cell", EMPTY_VALUE);
            statisticsCounts.setText("");
            return;
        }

        TerrainStatistics statistics = TerrainStatistics.calculate(altitudes);

        setStatistic(0, "Average altitude", String.format(Locale.ROOT,
                "%.1f", statistics.getAverageAltitude()));
        setStatistic(1, "Highest cell", statistics.getHighestAltitude()
                + ", row " + (statistics.getHighestRow() + 1)
                + ", column " + (statistics.getHighestColumn() + 1));
        setStatistic(2, "Lowest cell", statistics.getLowestAltitude()
                + ", row " + (statistics.getLowestRow() + 1)
                + ", column " + (statistics.getLowestColumn() + 1));

        int total = statistics.getOceanCount() + statistics.getBeachCount()
                + statistics.getGrasslandCount() + statistics.getForestCount()
                + statistics.getMountainCount();
        addBarSegment("biome-ocean", statistics.getOceanCount(), total);
        addBarSegment("biome-beach", statistics.getBeachCount(), total);
        addBarSegment("biome-grassland", statistics.getGrasslandCount(), total);
        addBarSegment("biome-forest", statistics.getForestCount(), total);
        addBarSegment("biome-mountain", statistics.getMountainCount(), total);
        statisticsCounts.setText(String.format(Locale.ROOT,
                "Ocean %d, Beach %d, Grassland %d, Forest %d, Mountain %d",
                statistics.getOceanCount(), statistics.getBeachCount(),
                statistics.getGrasslandCount(), statistics.getForestCount(),
                statistics.getMountainCount()));
    }

    private void setStatistic(int index, String name, String value) {
        statisticNames[index].setText(name);
        statisticValues[index].setText(value);
    }

    private void addBarSegment(String styleClass, int count, int total) {
        if (count <= 0 || total <= 0) return;

        Region segment = new Region();
        segment.getStyleClass().add(styleClass);
        segment.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(100.0 * count / total);
        statisticsBar.getColumnConstraints().add(column);
        statisticsBar.add(segment, statisticsBar.getColumnConstraints().size() - 1, 0);
    }

    private void refreshView() {
        renderCells();
        updateViewCaption();
        updateLegend();
        updateInformation();
        updateStatistics();
    }


    private void generateTerrain() {
        altitudes = generator.generate();
        weatherSeed = weatherRandom.nextLong();
        selectedRow = -1;
        selectedCol = -1;
        weatherData = null;

        terrainView.setSelected(true);
        terrainView.setDisable(false);
        weatherView.setDisable(true);
        weatherButton.setDisable(false);

        refreshView();
        statusLabel.setText("New terrain generated. Select a cell to inspect it.");
    }
}
