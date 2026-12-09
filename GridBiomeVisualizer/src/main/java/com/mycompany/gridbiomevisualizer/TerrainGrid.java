package com.mycompany.gridbiomevisualizer;

import java.net.URL;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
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
    private Timeline revealAnimation;
    private int selectedRow = -1;
    private int selectedCol = -1;

    /**
     * Builds the main interface: the toolbar at the top, the grid with its
     * legend on the left, the selected-cell and statistics boxes on the
     * right, and the status line at the bottom. No terrain exists yet.
     */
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

    /**
     * Creates the toolbar: the title, the Generate Terrain and Simulate
     * Weather buttons, the weather intensity slider and the Terrain/Weather
     * view switch, and connects each control to its action. Moving the
     * slider re-runs the weather once terrain exists.
     *
     * @return the toolbar
     */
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

    /**
     * Creates the line above the grid that names the current view and
     * says what the cells show.
     *
     * @return the caption row
     */
    private HBox createViewCaption() {
        viewName.getStyleClass().add("value");
        viewName.setMinWidth(Region.USE_PREF_SIZE);
        return new HBox(4, viewName, viewDescription);
    }

    /**
     * Creates the sunken frame that holds the grid and the "No terrain
     * yet" note. The frame always stays square, however the window is
     * resized.
     *
     * @return the grid area
     */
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

    /**
     * Creates the grid: a button for every cell plus the row and column
     * number labels along the top and left edges. The cells are laid out
     * as equal squares that fill the available space, and clicking one
     * selects it.
     *
     * @return the pane containing the cells and the number labels
     */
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

    /**
     * Creates one row or column number label for the edge of the grid.
     *
     * @param number the row or column number to show, starting at 1
     * @return the label
     */
    private Label createRuler(int number) {
        Label ruler = new Label(String.valueOf(number));
        ruler.getStyleClass().add("ruler");
        ruler.setAlignment(Pos.CENTER);
        ruler.setManaged(false);
        return ruler;
    }

    /**
     * Creates the "Selected cell" box with the position, altitude, biome,
     * temperature, precipitation and weather of the selected cell, and
     * the hint shown while no cell is selected.
     *
     * @return the group box
     */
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

    /**
     * Creates the statistics box: three value rows, the proportion bar
     * and the line of counts under it. The same box is used for terrain
     * and weather statistics; updateStatistics() fills it in.
     *
     * @return the group box
     */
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

    /**
     * Creates a row with a name on the left and its value in a sunken
     * readout on the right.
     *
     * @param name the label naming the value
     * @param value the label that shows the value
     * @return the row
     */
    private HBox readoutRow(Label name, Label value) {
        value.getStyleClass().addAll("readout", "value");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(8, name, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Creates a bordered box whose caption sits on the top border line.
     *
     * @param caption the caption of the box
     * @param content the nodes placed inside the box, top to bottom
     * @return the group box
     */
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

    /**
     * Creates a smaller group box for the toolbar, with less padding and
     * a smaller caption.
     *
     * @param caption the caption of the box
     * @param content the node placed inside the box
     * @return the group box
     */
    private StackPane compactGroupBox(Label caption, Node content) {
        StackPane holder = groupBox(caption, content);
        holder.getChildren().get(0).setStyle("-fx-padding: 10 12 8 12;");
        caption.getStyleClass().add("small");
        holder.setMinWidth(Region.USE_PREF_SIZE);
        return holder;
    }

    /**
     * Tells whether the weather view is on screen.
     *
     * @return true if Weather is selected and weather has been simulated
     */
    private boolean isShowingWeather() {
        return weatherView.isSelected() && weatherData != null;
    }

    /**
     * Selects a cell, highlights it and shows its values in the
     * "Selected cell" box. Does nothing except show a message if no
     * terrain has been generated.
     *
     * @param row the row index of the cell, starting at 0
     * @param col the column index of the cell, starting at 0
     */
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

    /**
     * Adds one entry to the legend: a colored square, a name and a short
     * explanation.
     *
     * @param name the name of the biome or weather condition
     * @param detail the explanation, such as an altitude range
     * @param styleClass the CSS class that gives the square its color
     */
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

    /**
     * Returns the legend text explaining when a weather condition occurs.
     *
     * @param condition the weather condition
     * @return the precipitation and temperature rule for the condition
     */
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

    /**
     * Rebuilds the legend for the current view: the weather conditions in
     * the weather view, otherwise the biomes with their altitude ranges.
     */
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

    /**
     * Updates the line above the grid to describe the current view.
     */
    private void updateViewCaption() {
        if (isShowingWeather()) {
            viewName.setText("Weather view.");
            viewDescription.setText("Each cell shows its biome under the simulated condition.");
        } else {
            viewName.setText("Terrain view.");
            viewDescription.setText("Each cell shows the biome for its altitude, from 0 to 100.");
        }
    }

    /**
     * Tells whether simulated weather exists for a cell.
     *
     * @param row the row index of the cell, starting at 0
     * @param col the column index of the cell, starting at 0
     * @return true if the cell has weather data with a condition
     */
    private boolean hasWeatherCell(int row, int col) {
        return weatherData != null && row >= 0 && row < weatherData.length
                && weatherData[row] != null && col >= 0
                && col < weatherData[row].length && weatherData[row][col] != null
                && weatherData[row][col].getCondition() != null;
    }


    /**
     * Loads the picture for a biome under a weather condition from the
     * textures folder, for example "forest_rain.gif". Clear weather
     * uses the "sunny.png" picture, which is also the fallback
     * when a combination has no picture of its own. Each picture is
     * loaded only once and then reused.
     *
     * @param biome the biome of the cell
     * @param condition the weather condition of the cell
     * @return the picture, or null if the biome has no picture at all
     */
    private Image loadTexture(BiomeMapper.Biome biome, WeatherSimulator.Condition condition) {
        String name = biome.name().toLowerCase(Locale.ROOT);
        String weather = condition == WeatherSimulator.Condition.CLEAR
                ? "sunny" : condition.name().toLowerCase(Locale.ROOT);
        String shortName = name.equals("ocean") ? "water"
                : name.equals("beach") ? "sand"
                : name.equals("grassland") ? "grass" : name;
        String prefix = weather.equals("cloudy") ? "windy"
                : weather.equals("rain") ? "rainy"
                : weather.equals("snow") ? "snowy" : "sunny";

        String[] candidates = {
                name + "_" + weather + ".gif",
                name + "_" + prefix + ".gif",
                (prefix + shortName).toUpperCase(Locale.ROOT) + ".gif",
                prefix + shortName + ".gif",
                name + "_" + weather + ".png",
                name + "_sunny.gif",
                name + "_sunny.png"
        };
        for (String candidate : candidates) {
            URL texture = getClass().getResource("/textures/" + candidate);
            if (texture != null) {
                Image image = textureCache.computeIfAbsent(texture.toExternalForm(), Image::new);
                if (!image.isError()) return image;
            }
        }
        return null;
    }

    /**
     * Shows a picture in a cell, stretched to fill it. If the picture is
     * missing or failed to load, the cell shows its background color
     * instead.
     *
     * @param cell the cell button to draw in
     * @param image the picture to show, or null for none
     */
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

    /**
     * Redraws every cell for the current view, setting its picture, its
     * color class, its screen-reader description and the selection
     * highlight. While there is no terrain, only the "No terrain yet"
     * note is shown.
     */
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

    /**
     * Tells whether a cell is selected and has a valid altitude.
     *
     * @return true if terrain exists and the selected position is inside
     *         it with an altitude from 0 to 100
     */
    private boolean hasSelectedCell() {
        return altitudes != null && selectedRow >= 0 && selectedCol >= 0
                && selectedRow < altitudes.length
                && altitudes[selectedRow] != null
                && selectedCol < altitudes[selectedRow].length
                && altitudes[selectedRow][selectedCol] >= 0
                && altitudes[selectedRow][selectedCol] <= 100;
    }

    /**
     * Updates the "Selected cell" box. With a cell selected it shows the
     * cell's values, using "Not simulated" for the weather values until
     * weather exists; otherwise it shows a hint instead of the values.
     */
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

    /**
     * Simulates new weather: picks a new random seed and then runs updateWeather(). Called when Simulate Weather is pressed.
     */
    private void simulateWeather() {
        weatherSeed = weatherRandom.nextLong();
        updateWeather();
    }

    /**
     * Runs the weather simulation with the current seed and the slider's
     * intensity, then switches to the weather view. Because the seed is
     * kept, moving the slider changes only the intensity and not the
     * random variation of each cell. If the simulation fails, the view
     * goes back to Terrain and the status line shows the reason.
     */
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

    /**
     * Fills in the statistics box for the current view. The weather view
     * shows temperature and precipitation figures with a bar of the
     * condition counts; the terrain view shows altitude figures with a
     * bar of the biome counts, or placeholders while there is no terrain.
     */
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

    /**
     * Sets the name and value of one row in the statistics box.
     *
     * @param index the row to change: 0, 1 or 2
     * @param name the name of the statistic
     * @param value the value to show
     */
    private void setStatistic(int index, String name, String value) {
        statisticNames[index].setText(name);
        statisticValues[index].setText(value);
    }

    /**
     * Adds one colored part to the statistics bar, as wide as its share
     * of the cells. Nothing is added when the count is zero.
     *
     * @param styleClass the CSS class that gives the part its color
     * @param count the number of cells this part stands for
     * @param total the number of cells in the whole bar
     */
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

    /**
     * Redraws everything that depends on the current view and data: the
     * cells, the caption, the legend, the selected-cell box and the
     * statistics.
     */
    private void refreshView() {
        renderCells();
        updateViewCaption();
        updateLegend();
        updateInformation();
        updateStatistics();
    }


    /**
     * Generates a new terrain and shows it in the terrain view. The
     * selection and any earlier weather are cleared, and Simulate
     * Weather becomes available. Called when Generate Terrain is pressed.
     */
    private void generateTerrain() {
        if (revealAnimation != null) {
            revealAnimation.stop();
            revealAnimation = null;
        }
        altitudes = generator.generate();
        weatherSeed = weatherRandom.nextLong();
        selectedRow = -1;
        selectedCol = -1;
        weatherData = null;

        terrainView.setSelected(true);
        terrainView.setDisable(false);
        weatherView.setDisable(true);
        weatherButton.setDisable(true);

        refreshView();
        revealTerrain();
    }

    /** Reveals the generated map clockwise, starting at the center. */
    private void revealTerrain() {
        if (revealAnimation != null) revealAnimation.stop();
        generateButton.setDisable(false);
        weatherButton.setDisable(true);
        weatherIntensitySlider.setDisable(true);
        terrainView.setDisable(true);
        statusLabel.setText("Generating terrain...");
        for (Button[] row : cells) {
            for (Button cell : row) {
                cell.setGraphic(null);
                cell.getStyleClass().setAll("terrain-cell");
                cell.setAccessibleText("Terrain not yet revealed");
                cell.setMouseTransparent(true);
                cell.setFocusTraversable(false);
            }
        }

        revealAnimation = new Timeline();
        int row = (GRID_SIZE - 1) / 2;
        int col = (GRID_SIZE - 1) / 2;
        int[] dr = {0, 1, 0, -1};
        int[] dc = {1, 0, -1, 0};
        int direction = 0;
        int length = 1;
        int revealed = 0;
        revealed = scheduleReveal(row, col, revealed);
        while (revealed < GRID_SIZE * GRID_SIZE) {
            for (int turn = 0; turn < 2 && revealed < GRID_SIZE * GRID_SIZE; turn++) {
                for (int step = 0; step < length && revealed < GRID_SIZE * GRID_SIZE; step++) {
                    row += dr[direction];
                    col += dc[direction];
                    if (row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE) {
                        revealed = scheduleReveal(row, col, revealed);
                    }
                }
                direction = (direction + 1) % 4;
            }
            length++;
        }
        revealAnimation.setOnFinished(event -> {
            revealAnimation = null;
            for (Button[] cellRow : cells) {
                for (Button cell : cellRow) {
                    cell.setMouseTransparent(false);
                    cell.setFocusTraversable(true);
                }
            }
            generateButton.setDisable(false);
            weatherButton.setDisable(false);
            weatherIntensitySlider.setDisable(false);
            terrainView.setDisable(false);
            statusLabel.setText("New terrain generated. Select a cell to inspect it.");
        });
        revealAnimation.playFromStart();
    }

    private int scheduleReveal(int row, int col, int index) {
        Button cell = cells[row][col];
        revealAnimation.getKeyFrames().add(new KeyFrame(
                Duration.millis(25 * (index + 1)), event -> {
            int altitude = altitudes[row][col];
            BiomeMapper.Biome biome = BiomeMapper.classify(altitude);
            showTexture(cell, loadTexture(biome, WeatherSimulator.Condition.CLEAR));
            cell.getStyleClass().setAll("terrain-cell",
                    "biome-" + biome.name().toLowerCase(Locale.ROOT));
            cell.setAccessibleText("Row " + (row + 1) + ", column " + (col + 1)
                    + ": altitude " + altitude + ", " + biome.getDisplayName());
        }));
        return index + 1;
    }

}
