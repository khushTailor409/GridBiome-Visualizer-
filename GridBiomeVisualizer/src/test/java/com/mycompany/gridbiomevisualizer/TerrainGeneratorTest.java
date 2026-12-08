/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gridbiomevisualizer;

import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Tergah
 */
public class TerrainGeneratorTest {
    
    @Test
    public void generatedMapHasOneHundredValidAltitudeCells() {
        TerrainGenerator generator = new TerrainGenerator(new Random(12345L));
        int[][] altitudes = generator.generate();

        assertEquals(TerrainGenerator.GRID_SIZE, altitudes.length);

        int cellCount = 0;
        for (int row = 0; row < altitudes.length; row++) {
            assertEquals(TerrainGenerator.GRID_SIZE, altitudes[row].length);

            for (int col = 0; col < altitudes[row].length; col++) {
                assertTrue(altitudes[row][col] >= 0, "Altitude must be at least 0");
                assertTrue(altitudes[row][col] <= 100, "Altitude must be at most 100");
                cellCount++;
            }
        }

        assertEquals(100, cellCount);
    }  
    
    @Test
    public void smoothingReducesNeighborDifferences() {
        long seed = 12345L;
        int[][] rawAltitudes = createRawMap(seed);
        int[][] generatedAltitudes = new TerrainGenerator(new Random(seed)).generate();

        double rawDifference = averageNeighborDifference(rawAltitudes);
        double smoothedDifference = averageNeighborDifference(generatedAltitudes);

        assertTrue(smoothedDifference < rawDifference,
                "Smoothing should reduce the average difference between direct neighbors");
    }

    @Test
    public void oneSmoothingPassUsesTheCurrentCellAndItsDirectNeighbors() {
        int[][] source = new int[TerrainGenerator.GRID_SIZE][TerrainGenerator.GRID_SIZE];

        for (int row = 0; row < source.length; row++) {
            for (int col = 0; col < source[row].length; col++) {
                source[row][col] = 50;
            }
        }

        source[5][5] = 100;

        TerrainGenerator generator = new TerrainGenerator(new Random(1L));
        int[][] smoothed = generator.smooth(source);

        assertEquals(75, smoothed[5][5]);
        assertEquals(56, smoothed[4][5]);
        assertEquals(50, smoothed[4][4]);

        assertEquals(100, source[5][5]);
        assertEquals(50, source[4][5]);
    }
    
    private int[][] createRawMap(long seed) {
        Random random = new Random(seed);
        int[][] raw = new int[TerrainGenerator.GRID_SIZE][TerrainGenerator.GRID_SIZE];

        for (int row = 0; row < raw.length; row++) {
            for (int col = 0; col < raw[row].length; col++) {
                raw[row][col] = random.nextInt(101);
            }
        }

        return raw;
    }

    private double averageNeighborDifference(int[][] values) {
        int differenceTotal = 0;
        int comparisons = 0;

        for (int row = 0; row < values.length; row++) {
            for (int col = 0; col < values[row].length; col++) {
                if (row + 1 < values.length) {
                    differenceTotal += Math.abs(values[row][col] - values[row + 1][col]);
                    comparisons++;
                }

                if (col + 1 < values[row].length) {
                    differenceTotal += Math.abs(values[row][col] - values[row][col + 1]);
                    comparisons++;
                }
            }
        }

        return (double) differenceTotal / comparisons;
    }
}
