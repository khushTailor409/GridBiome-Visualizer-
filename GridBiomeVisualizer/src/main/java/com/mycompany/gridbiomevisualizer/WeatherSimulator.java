/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gridbiomevisualizer;

import java.util.Objects;
import java.util.Random;

/**
 *
 * @author BAF
 */
public class WeatherSimulator {
    /**
     * The weather conditions a cell can have.
     */
    public enum Condition {
        CLEAR("Clear"),
        CLOUDY("Cloudy"),
        RAIN("Rain"),
        SNOW("Snow");

        private final String displayName;

        /**
         * Creates a condition.
         *
         * @param displayName the name shown to the user
         */
        Condition(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * The simulated weather of one cell. Its values cannot be changed
     * after it is created.
     */
    public static final class WeatherData {
        private final double temperature;
        private final double precipitation;
        private final Condition condition;

        /**
         * Stores the weather of one cell.
         *
         * @param temperature the temperature in degrees Celsius
         * @param precipitation the precipitation as a percentage, 0 to 100
         * @param condition the condition that results from the two values
         */
        private WeatherData(double temperature, double precipitation, Condition condition) {
            this.temperature = temperature;
            this.precipitation = precipitation;
            this.condition = condition;
        }

        public double getTemperature() {
            return temperature;
        }

        public double getPrecipitation() {
            return precipitation;
        }

        public Condition getCondition() {
            return condition;
        }
    }

    private final Random random;

    /**
     * Creates a simulator that produces different weather every time.
     */
    public WeatherSimulator() {
        this(new Random());
    }

    /**
     * Creates a simulator that uses the given random source. Passing a
     * seeded Random makes the weather repeatable.
     *
     * @param random the source of random numbers
     * @throws NullPointerException if random is null
     */
    public WeatherSimulator(Random random) {
        this.random = Objects.requireNonNull(random, "Random generator cannot be null.");
    }

    /**
     * Simulates the weather for a terrain grid at full (100%) intensity.
     *
     * @param altitudes the terrain grid, 10 rows and columns of altitudes from 0 to 100
     *        rows and columns of altitudes from 0 to 100
     * @return the weather of every cell, in the same positions
     * @throws IllegalArgumentException if the grid is missing, has the
     *         wrong size, or contains an altitude outside 0 to 100
     */
    public WeatherData[][] simulate(int[][] altitudes) {
        return simulate(altitudes, 100);
    }

    /**
     * Simulates the weather for a terrain grid. Each cell gets its own
     * random precipitation variation between -15 and 15 and is then
     * calculated with calculate(int altitude, int variation, int intensity).
     *
     * @param altitudes the terrain grid, 10 rows and columns of altitudes from 0 to 100
     *        rows and columns of altitudes from 0 to 100
     * @param intensity the weather intensity, from 0 to 100; higher
     *        values mean more precipitation
     * @return the weather of every cell, in the same positions
     * @throws IllegalArgumentException if the grid is missing, has the
     *         wrong size, or contains an altitude outside 0 to 100, or
     *         if the intensity is outside 0 to 100
     */
    public WeatherData[][] simulate(int[][] altitudes, int intensity) {
        validateAltitudeGrid(altitudes);

        if (intensity < 0 || intensity > 100) {
            throw new IllegalArgumentException(
                    "Weather intensity must be between 0 and 100.");
        }

        int variationLimit = 15;
        WeatherData[][] results = new WeatherData[altitudes.length][];

        for (int row = 0; row < altitudes.length; row++) {
            results[row] = new WeatherData[altitudes[row].length];

            for (int col = 0; col < altitudes[row].length; col++) {
                int variation = random.nextInt(variationLimit * 2 + 1)
                        - variationLimit;
                results[row][col] = calculate(altitudes[row][col], variation, intensity);
            }
        }

        return results;
    }

    /**
     * Checks that a terrain grid can be used for the simulation.
     *
     * @param altitudes the terrain grid to check
     * @throws IllegalArgumentException if the grid or one of its rows is
     *         missing, the grid is not 10 rows and columns, or an altitude is outside 0 to 100
     *         rows and columns, or an altitude is outside 0 to 100
     */
    private static void validateAltitudeGrid(int[][] altitudes) {
        int size = TerrainGenerator.GRID_SIZE;
        if (altitudes == null) {
            throw new IllegalArgumentException("Terrain data is missing. Generate terrain first.");
        }
        if (altitudes.length != size) {
            throw new IllegalArgumentException("Terrain data must contain " + size + " rows.");
        }
        for (int row = 0; row < size; row++) {
            if (altitudes[row] == null) {
                throw new IllegalArgumentException("Terrain row " + (row + 1) + " is missing.");
            }
            if (altitudes[row].length != size) {
                throw new IllegalArgumentException("Terrain row " + (row + 1) + " must contain " + size + " columns.");
            }
            for (int col = 0; col < size; col++) {
                int altitude = altitudes[row][col];
                if (altitude < 0 || altitude > 100) {
                    throw new IllegalArgumentException("Altitude at row " + (row + 1)
                            + ", column " + (col + 1) + " must be between 0 and 100.");
                }
            }
        }
    }

    /**
     * Calculates the weather of one cell at full (100%) intensity.
     *
     * @param altitude the altitude of the cell, from 0 to 100
     * @param variation the precipitation variation, from -15 to 15
     * @return the weather of the cell
     * @throws IllegalArgumentException if the altitude or variation is
     *         out of range
     */
    public static WeatherData calculate(int altitude, int variation) {
        return calculate(altitude, variation, 100);
    }

    /**
     * Calculates the weather of one cell. The temperature drops with
     * altitude. The precipitation rises
     * with altitude and intensity and is kept between 0 and 100.
     *
     * @param altitude the altitude of the cell, from 0 to 100
     * @param variation the precipitation variation, from -15 to 15
     * @param intensity the weather intensity, from 0 to 100
     * @return the weather of the cell
     * @throws IllegalArgumentException if the altitude, variation or
     *         intensity is out of range
     */
    public static WeatherData calculate(int altitude, int variation, int intensity) {
        if (altitude < 0 || altitude > 100 || variation < -15 || variation > 15) {
            throw new IllegalArgumentException("Invalid altitude or precipitation variation.");
        }
        if (intensity < 0 || intensity > 100) {
            throw new IllegalArgumentException("Weather intensity must be between 0 and 100.");
        }
        double temperature = 25 - 0.30 * altitude;
        double precipitation = Math.max(0, Math.min(100,
                10 + 0.5 * altitude + variation + (intensity - 50) * 0.8));
        return new WeatherData(temperature, precipitation,
                classify(temperature, precipitation));
    }

    /**
     * Finds the weather condition for a temperature and precipitation:
     * Snow at 0 degrees or below with 40% or more precipitation, Rain
     * above 0 degrees with 60% or more, Cloudy for any other cell with
     * 40% or more, and Clear below 40%.
     *
     * @param temperature the temperature in degrees Celsius
     * @param precipitation the precipitation as a percentage
     * @return the matching condition
     */
    public static Condition classify(double temperature, double precipitation) {
        if (temperature <= 0 && precipitation >= 40) return Condition.SNOW;
        if (temperature > 0 && precipitation >= 60) return Condition.RAIN;
        if (precipitation >= 40) return Condition.CLOUDY;
        return Condition.CLEAR;
    }
}
