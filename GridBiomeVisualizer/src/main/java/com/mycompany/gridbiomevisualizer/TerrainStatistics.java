package com.mycompany.gridbiomevisualizer;

/**
 * Summary of a terrain grid: the average altitude, the lowest and highest
 * cells, and how many cells belong to each biome.
 */
public final class TerrainStatistics {
    private final double averageAltitude;
    private final int lowestAltitude;
    private final int lowestRow;
    private final int lowestColumn;
    private final int highestAltitude;
    private final int highestRow;
    private final int highestColumn;
    private final int oceanCount;
    private final int beachCount;
    private final int grasslandCount;
    private final int forestCount;
    private final int mountainCount;

    /**
     * Stores the calculated values. Use calculate(int[][] altitudes) to
     * create an instance.
     *
     * @param averageAltitude the mean altitude of all cells
     * @param lowestAltitude the smallest altitude in the grid
     * @param lowestRow the row index of the lowest cell
     * @param lowestColumn the column index of the lowest cell
     * @param highestAltitude the largest altitude in the grid
     * @param highestRow the row index of the highest cell
     * @param highestColumn the column index of the highest cell
     * @param oceanCount the number of ocean cells
     * @param beachCount the number of beach cells
     * @param grasslandCount the number of grassland cells
     * @param forestCount the number of forest cells
     * @param mountainCount the number of mountain cells
     */
    private TerrainStatistics(double averageAltitude,
            int lowestAltitude, int lowestRow, int lowestColumn,
            int highestAltitude, int highestRow, int highestColumn,
            int oceanCount, int beachCount, int grasslandCount,
            int forestCount, int mountainCount) {
        this.averageAltitude = averageAltitude;
        this.lowestAltitude = lowestAltitude;
        this.lowestRow = lowestRow;
        this.lowestColumn = lowestColumn;
        this.highestAltitude = highestAltitude;
        this.highestRow = highestRow;
        this.highestColumn = highestColumn;
        this.oceanCount = oceanCount;
        this.beachCount = beachCount;
        this.grasslandCount = grasslandCount;
        this.forestCount = forestCount;
        this.mountainCount = mountainCount;
    }
    
    /**
     * Calculates the statistics for a terrain grid. If several cells share
     * the lowest or highest altitude, the first one found going row by
     * row, left to right, is reported.
     *
     * @param altitudes the terrain grid, 10 rows and columns of altitudes from 0 to 100
     *        rows and columns of altitudes from 0 to 100
     * @return the statistics for the grid
     * @throws IllegalArgumentException if the grid is missing, has the
     *         wrong size, or contains an altitude outside 0 to 100
     */
    public static TerrainStatistics calculate(int[][] altitudes) {
        validateAltitudeGrid(altitudes);

        int total = 0;
        int lowestAltitude = Integer.MAX_VALUE;
        int highestAltitude = Integer.MIN_VALUE;
        int lowestRow = 0;
        int lowestColumn = 0;
        int highestRow = 0;
        int highestColumn = 0;
        int oceanCount = 0;
        int beachCount = 0;
        int grasslandCount = 0;
        int forestCount = 0;
        int mountainCount = 0;

        for (int row = 0; row < TerrainGenerator.GRID_SIZE; row++) {
            for (int column = 0; column < TerrainGenerator.GRID_SIZE;
                    column++) {
                int altitude = altitudes[row][column];
                total += altitude;

                if (altitude < lowestAltitude) {
                    lowestAltitude = altitude;
                    lowestRow = row;
                    lowestColumn = column;
                }

                if (altitude > highestAltitude) {
                    highestAltitude = altitude;
                    highestRow = row;
                    highestColumn = column;
                }

                switch (BiomeMapper.classify(altitude)) {
                    case OCEAN:
                        oceanCount++;
                        break;
                    case BEACH:
                        beachCount++;
                        break;
                    case GRASSLAND:
                        grasslandCount++;
                        break;
                    case FOREST:
                        forestCount++;
                        break;
                    case MOUNTAIN:
                        mountainCount++;
                        break;
                    default:
                        throw new IllegalStateException("Unknown biome.");
                }
            }
        }

        int cellCount = TerrainGenerator.GRID_SIZE * TerrainGenerator.GRID_SIZE;

        return new TerrainStatistics(
                (double) total / cellCount,
                lowestAltitude, lowestRow, lowestColumn,
                highestAltitude, highestRow, highestColumn,
                oceanCount, beachCount, grasslandCount,
                forestCount, mountainCount);
    }
    
    /**
     * Checks that a terrain grid can be used for the calculation.
     *
     * @param altitudes the terrain grid to check
     * @throws IllegalArgumentException if the grid or one of its rows is
     *         missing, the grid is not 10 rows and columns, or an altitude is outside 0 to 100
     *         rows and columns, or an altitude is outside 0 to 100
     */
    private static void validateAltitudeGrid(int[][] altitudes) {
        if (altitudes == null
                || altitudes.length != TerrainGenerator.GRID_SIZE) {
            throw new IllegalArgumentException(
                    "Terrain data must contain "
                    + TerrainGenerator.GRID_SIZE + " rows.");
        }

        for (int row = 0; row < TerrainGenerator.GRID_SIZE; row++) {
            if (altitudes[row] == null
                    || altitudes[row].length != TerrainGenerator.GRID_SIZE) {
                throw new IllegalArgumentException(
                        "Each terrain row must contain "
                        + TerrainGenerator.GRID_SIZE + " columns.");
            }

            for (int column = 0; column < TerrainGenerator.GRID_SIZE;
                    column++) {
                int altitude = altitudes[row][column];

                if (altitude < 0 || altitude > 100) {
                    throw new IllegalArgumentException(
                            "Altitude values must be between 0 and 100.");
                }
            }
        }
    }
    
    public double getAverageAltitude() {
        return averageAltitude;
    }

    public int getLowestAltitude() {
        return lowestAltitude;
    }

    public int getLowestRow() {
        return lowestRow;
    }

    public int getLowestColumn() {
        return lowestColumn;
    }

    public int getHighestAltitude() {
        return highestAltitude;
    }

    public int getHighestRow() {
        return highestRow;
    }

    public int getHighestColumn() {
        return highestColumn;
    }
    
    public int getOceanCount() {
        return oceanCount;
    }
    
    public int getBeachCount() {
        return beachCount;
    }
    
    public int getGrasslandCount() {
        return grasslandCount;
    }
    
    public int getForestCount() {
        return forestCount;
    }
    
    public int getMountainCount() {
        return mountainCount;
    }
}
