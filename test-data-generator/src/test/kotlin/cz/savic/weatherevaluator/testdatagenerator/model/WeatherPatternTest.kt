package cz.savic.weatherevaluator.testdatagenerator.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class WeatherPatternTest {

    private val weatherPattern = WeatherPattern()

    @Test
    fun `generateDailyAggregates calculates correct values for multiple hourly data points`() {
        val hourlyData = listOf(
            WeatherData(temperature = 10.0, precipitation = 0.5, windSpeed = 5.0),
            WeatherData(temperature = 15.0, precipitation = 1.0, windSpeed = 10.0),
            WeatherData(temperature = 20.0, precipitation = 0.0, windSpeed = 7.5),
            WeatherData(temperature = 12.0, precipitation = 2.5, windSpeed = 6.0)
        )

        val result = weatherPattern.generateDailyAggregates(hourlyData)

        assertEquals(10.0, result.temperatureMin)
        assertEquals(20.0, result.temperatureMax)
        assertEquals(14.25, result.temperatureMean)
        assertEquals(4.0, result.precipitationSum)
        assertEquals(10.0, result.windSpeedMax)
    }

    @Test
    fun `generateDailyAggregates handles single hourly data point`() {
        val hourlyData = listOf(
            WeatherData(temperature = 15.5, precipitation = 1.2, windSpeed = 8.3)
        )

        val result = weatherPattern.generateDailyAggregates(hourlyData)

        assertEquals(15.5, result.temperatureMin)
        assertEquals(15.5, result.temperatureMax)
        assertEquals(15.5, result.temperatureMean)
        assertEquals(1.2, result.precipitationSum)
        assertEquals(8.3, result.windSpeedMax)
    }

    @Test
    fun `generateDailyAggregates handles zero precipitation and wind`() {
        val hourlyData = listOf(
            WeatherData(temperature = 18.0, precipitation = 0.0, windSpeed = 0.0),
            WeatherData(temperature = 22.0, precipitation = 0.0, windSpeed = 0.0)
        )

        val result = weatherPattern.generateDailyAggregates(hourlyData)

        assertEquals(18.0, result.temperatureMin)
        assertEquals(22.0, result.temperatureMax)
        assertEquals(20.0, result.temperatureMean)
        assertEquals(0.0, result.precipitationSum)
        assertEquals(0.0, result.windSpeedMax)
    }

    @Test
    fun `generateDailyAggregates throws exception for empty list`() {
        val exception = assertFailsWith<IllegalArgumentException> {
            weatherPattern.generateDailyAggregates(emptyList())
        }

        assertEquals("Cannot generate daily aggregates from empty hourly data", exception.message)
    }

    @Test
    fun `generateDailyAggregates calculates correct mean for 24 hours`() {
        val hourlyData = (0..23).map {
            WeatherData(temperature = 10.0 + it, precipitation = 0.5, windSpeed = 5.0)
        }

        val result = weatherPattern.generateDailyAggregates(hourlyData)

        assertEquals(10.0, result.temperatureMin)
        assertEquals(33.0, result.temperatureMax)
        assertEquals(21.5, result.temperatureMean)
        assertEquals(12.0, result.precipitationSum)
    }
}
