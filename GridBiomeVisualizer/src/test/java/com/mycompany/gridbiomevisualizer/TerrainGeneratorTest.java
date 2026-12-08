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
    
}
