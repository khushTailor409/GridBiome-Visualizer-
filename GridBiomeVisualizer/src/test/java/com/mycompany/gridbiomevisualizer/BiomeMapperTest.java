/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.gridbiomevisualizer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Tergah
 */
public class BiomeMapperTest {
    
    @Test
    public void classifiesEveryBiomeBoundaryCorrectly() {
        assertEquals(BiomeMapper.Biome.OCEAN, BiomeMapper.classify(0));
        assertEquals(BiomeMapper.Biome.OCEAN, BiomeMapper.classify(20));

        assertEquals(BiomeMapper.Biome.BEACH, BiomeMapper.classify(21));
        assertEquals(BiomeMapper.Biome.BEACH, BiomeMapper.classify(30));

        assertEquals(BiomeMapper.Biome.GRASSLAND, BiomeMapper.classify(31));
        assertEquals(BiomeMapper.Biome.GRASSLAND, BiomeMapper.classify(60));

        assertEquals(BiomeMapper.Biome.FOREST, BiomeMapper.classify(61));
        assertEquals(BiomeMapper.Biome.FOREST, BiomeMapper.classify(80));

        assertEquals(BiomeMapper.Biome.MOUNTAIN, BiomeMapper.classify(81));
        assertEquals(BiomeMapper.Biome.MOUNTAIN, BiomeMapper.classify(100));
    }
    
    @Test
    public void rejectsAltitudeBelowZero() {
        assertThrows(IllegalArgumentException.class,
                () -> BiomeMapper.classify(-1));
    }

    @Test
    public void rejectsAltitudeAboveOneHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> BiomeMapper.classify(101));
    }
}
