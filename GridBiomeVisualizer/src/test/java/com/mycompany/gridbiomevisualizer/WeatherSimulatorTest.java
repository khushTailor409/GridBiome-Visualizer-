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
public class WeatherSimulatorTest {
    
    @Test
    public void calculatesTemperatureAndPrecipitationFromKnownValues() {
        WeatherSimulator.WeatherData data = WeatherSimulator.calculate(40, -10);

        assertEquals(13.0, data.getTemperature(), 0.000001);
        assertEquals(40.0, data.getPrecipitation(), 0.000001);
        assertEquals(WeatherSimulator.Condition.CLOUDY, data.getCondition());
    }
    
    @Test
    public void allAllowedInputsProduceTemperaturesAndPrecipitationInRange() {
        for (int altitude = 0; altitude <= 100; altitude++) {
            for (int variation = -15; variation <= 15; variation++) {
                WeatherSimulator.WeatherData data =
                        WeatherSimulator.calculate(altitude, variation);

                double expectedTemperature = 25 - 0.30 * altitude;
                double expectedPrecipitation = Math.max(0,
                        Math.min(100, 30 + 0.5 * altitude + variation));

                assertEquals(expectedTemperature, data.getTemperature(), 0.000001);
                assertEquals(expectedPrecipitation, data.getPrecipitation(), 0.000001);
                assertTrue(data.getTemperature() >= -5.0);
                assertTrue(data.getTemperature() <= 25.0);
                assertTrue(data.getPrecipitation() >= 0.0);
                assertTrue(data.getPrecipitation() <= 100.0);
            }
        }
    }

    @Test
    public void classifiesSnowRainCloudyAndClearAtTheirBoundaries() {
        assertEquals(WeatherSimulator.Condition.SNOW,
                WeatherSimulator.classify(0.0, 40.0));
        assertEquals(WeatherSimulator.Condition.SNOW,
                WeatherSimulator.classify(-0.1, 40.0));
        assertEquals(WeatherSimulator.Condition.SNOW,
                WeatherSimulator.classify(0.0, 60.0));

        assertEquals(WeatherSimulator.Condition.CLOUDY,
                WeatherSimulator.classify(0.1, 40.0));
        assertEquals(WeatherSimulator.Condition.CLOUDY,
                WeatherSimulator.classify(0.1, 59.99));

        assertEquals(WeatherSimulator.Condition.RAIN,
                WeatherSimulator.classify(0.1, 60.0));

        assertEquals(WeatherSimulator.Condition.CLEAR,
                WeatherSimulator.classify(0.1, 39.99));
        assertEquals(WeatherSimulator.Condition.CLEAR,
                WeatherSimulator.classify(-0.1, 39.99));
    }

    @Test
    public void highAltitudeCanProduceBelowZeroSnow() {
        WeatherSimulator.WeatherData data = WeatherSimulator.calculate(84, -15);

        assertTrue(data.getTemperature() <= 0.0);
        assertTrue(data.getPrecipitation() >= 40.0);
        assertEquals(WeatherSimulator.Condition.SNOW, data.getCondition());
    }

    @Test
    public void rejectsAltitudeOutsideTheAllowedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> WeatherSimulator.calculate(101, 0));
    }

    @Test
    public void rejectsVariationOutsideTheAllowedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> WeatherSimulator.calculate(50, 16));
    }
}
