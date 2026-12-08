# GridBiome Visualizer

**By Khush Tailor, Joan Antonio, and Tergah Bafumba-Morneault**

**Course:** Computer Science & Mathematics - Program Development in a Graphical Environment  
**Date:** September 13, 2026  
**Instructor:** Nagat Drawel

## Project Overview

GridBiome Visualizer is a JavaFX application that generates and displays a 10 × 10 environmental terrain map. Each cell represents a location and has an altitude value between 0 and 100. The application groups nearby altitude values and smooths the terrain so that neighbouring cells form more natural-looking regions instead of completely unrelated values.

Each altitude is classified into one of five biomes: **Ocean, Beach, Grassland, Forest,** or **Mountain**. The terrain view uses visual textures and a legend to help users identify the biomes. Users can select any cell to see its row, column, altitude, and biome.

The application also provides a basic weather simulation. Weather is calculated using the terrain's altitude and the selected weather intensity. Users can view estimated temperature, precipitation, and weather conditions such as Clear, Cloudy, Rain, and Snow. The weather view changes the grid's display without replacing the original terrain data.

The purpose of the project is to demonstrate how environmental data can be generated, classified, visualized, and analyzed through a graphical application. The simulation is an educational model and is not intended to provide real weather forecasts.

## Main Features

- **Terrain generation:** Creates a new 10 × 10 grid with altitude values from 0 to 100. Neighbouring values are smoothed to produce connected terrain regions.
- **Biome classification:** Assigns each cell to Ocean (0–20), Beach (21–30), Grassland (31–60), Forest (61–80), or Mountain (81–100).
- **Cell information:** Select a cell to view its position, altitude, and biome. After weather has been simulated, the selected cell also displays its temperature, precipitation, and weather condition.
- **Weather simulation:** Generates Clear, Cloudy, Rain, or Snow conditions based on altitude and weather intensity.
- **Weather controls:** Adjust the weather intensity with the slider and switch between the Terrain and Weather views.
- **Statistics:** Displays the average altitude, highest and lowest cells, and biome counts. In Weather view, it displays average temperature, temperature range, average precipitation, and the number of cells for each weather condition.

## How to Run the Application

### Requirements

- Java Development Kit (JDK) 17 or newer
- Apache Maven
- NetBeans IDE (optional, but recommended for opening the project)

The project uses Maven to manage its JavaFX dependency.

### Run with Maven

1. Clone the repository:

   ```bash
   git clone https://github.com/khushTailor409/GridBiome-Visualizer-.git
   ```

2. Open a terminal and move into the Maven project folder:

   ```bash
   cd GridBiome-Visualizer-/GridBiomeVisualizer
   ```

3. Run the application:

   ```bash
   mvn clean javafx:run
   ```

Maven will resolve the project dependencies and launch the JavaFX application.

### Run with NetBeans

1. Clone or download the repository.
2. In NetBeans, select **File → Open Project**.
3. Open the `GridBiomeVisualizer` folder, which contains the `pom.xml` file.
4. Allow Maven to load the project and its dependencies.
5. Run the project from NetBeans.

### Basic Application Steps

1. When the application opens, select **Play** on the welcome screen.
2. Select **Generate Terrain** to create a new 10 × 10 terrain map.
3. Select a cell in the grid to inspect its position, altitude, and biome.
4. Select **Simulate Weather** to calculate weather conditions for the generated terrain.
5. Use the **Terrain** and **Weather** radio buttons to switch between the two views.
6. Adjust the weather intensity slider to update the weather simulation.
7. Review the statistics panel to examine the terrain or weather data. Generate Terrain again to explore a different map.

## Teamwork Summary

The project was completed collaboratively by three team members. All three members contributed to the initial project setup and architecture, project documentation, weather display, application integration, testing and debugging, Git collaboration, and the final report and presentation.

- **Khush Tailor:** Worked on terrain generation, biome classification and display, and the terrain statistics functionality. Also contributed to the shared project setup, documentation, weather display, integration, testing, Git collaboration, and final report and presentation.
- **Joan Antonio:** Worked on the main application interface and cell information functionality, and contributed to the final interface improvements. Also contributed to the shared project setup, documentation, weather display, integration, testing, Git collaboration, and final report and presentation.
- **Tergah Bafumba-Morneault:** Worked on weather calculations, biome classification and display, and final interface improvements. Also contributed to the shared project setup, documentation, weather display, integration, testing, Git collaboration, and final report and presentation.

## Project Links

- **GitHub Repository:** [GridBiome Visualizer](https://github.com/khushTailor409/GridBiome-Visualizer-)
- **Trello Board:** [GridBiome Visualizer - Trello](https://trello.com/b/guOUx0H8/gridbiome-visualize)
