/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gridbiomevisualizer;

import java.util.Random;

/**
 *
 * @author BAF
 */
public class TerrainGenerator {

    public static final int GRID_SIZE = 10;
    private static final int SMOOTHING_PASSES = 5;
    private final Random random;

    /**
     * Creates a generator that produces a different map every time.
     */
    public TerrainGenerator() {
        this(new Random());
    }

    /**
     * Creates a generator that uses the given random source. Passing a
     * seeded Random makes the maps repeatable, which is useful
     * in tests.
     *
     * @param random the source of random numbers
     */
    public TerrainGenerator(Random random) {
        this.random = random;
    }

    /**
     * Generates a new map of altitudes. The grid is split into a few
     * regions that each get a random base altitude, every cell is set to
     * its region's altitude plus or minus up to 5, and the result is
     * smoothed several times so neighboring cells blend together.
     *
     * @return a 10 by 10 grid of altitudes, each from 0 to 100
     */
    public int[][] generate() {
        int[][] altitudes = new int[GRID_SIZE][GRID_SIZE];

        int[][] regions = new int[4][3];

        for (int row = 0; row < regions.length; row++) {
            for (int col = 0; col < regions[row].length; col++) {
                regions[row][col] = random.nextInt(101);
            }
        }

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int regionRow = Math.min(row / 3, regions.length - 1);
                int regionCol = Math.min(col / 4, regions[0].length - 1);

                altitudes[row][col] = regions[regionRow][regionCol]
                        + random.nextInt(11) - 5;

                altitudes[row][col] = Math.max(0,
                        Math.min(100, altitudes[row][col]));
            }
        }

        for (int pass = 0; pass < SMOOTHING_PASSES; pass++) {
            altitudes = smooth(altitudes);
        }

        return altitudes;
    }

    /**
     * Runs one smoothing pass. Each cell becomes a weighted average of
     * itself (weight 4) and the cells directly above, below, left and
     * right of it (weight 1 each); neighbors outside the grid are
     * skipped. The source grid is not changed.
     *
     * @param source the altitudes to smooth
     * @return a new grid with the smoothed altitudes, each from 0 to 100
     */
    int[][] smooth(int[][] source) {
        int[][] result = new int[GRID_SIZE][GRID_SIZE];
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int sum = source[row][col] * 4;
                int weight = 4;

                for (int[] direction : directions) {
                    int neighborRow = row + direction[0];
                    int neighborCol = col + direction[1];

                    if (neighborRow >= 0 && neighborRow < GRID_SIZE
                            && neighborCol >= 0 && neighborCol < GRID_SIZE) {
                        sum += source[neighborRow][neighborCol];
                        weight++;
                    }
                }

                int altitude = (int) Math.round((double) sum / weight);
                result[row][col] = Math.max(0, Math.min(100, altitude));
            }
        }

        return result;
    }
}