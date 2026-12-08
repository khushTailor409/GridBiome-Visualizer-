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
public class WeatherStatisticsTest {

    @Test
    public void calculatesStatisticsFromKnownWeatherCells() {
        WeatherSimulator.WeatherData[][] data = {
            {
                WeatherSimulator.calculate(0, 0),
                WeatherSimulator.calculate(20, 0),
                WeatherSimulator.calculate(60, 0),
                WeatherSimulator.calculate(100, 0)
            }
        };

        WeatherStatistics statistics = WeatherStatistics.calculate(data);

        assertEquals(11.5, statistics.getAverageTemperature(), 0.000001);
        assertEquals(-5.0, statistics.getMinimumTemperature(), 0.000001);
        assertEquals(25.0, statistics.getMaximumTemperature(), 0.000001);
        assertEquals(52.5, statistics.getAveragePrecipitation(), 0.000001);
        assertEquals(4, statistics.getTotalCells());

        assertEquals(1, statistics.getClearCount());
        assertEquals(1, statistics.getCloudyCount());
        assertEquals(1, statistics.getRainCount());
        assertEquals(1, statistics.getSnowCount());
    }
} 
