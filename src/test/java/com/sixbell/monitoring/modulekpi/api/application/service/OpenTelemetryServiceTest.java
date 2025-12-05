package com.sixbell.monitoring.modulekpi.api.application.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenTelemetryServiceTest {

    @Mock
    private MeterRegistry meterRegistry;

    private OpenTelemetryService openTelemetryService;

    @BeforeEach
    void setUp() {
        openTelemetryService = new OpenTelemetryService(meterRegistry);
    }

    @Test
    void sendMetric_WithMetricNameAndValue_ShouldCallMeterRegistryGauge() {
        // Arrange
        String metricName = "test_metric";
        double value = 42.5;

        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName, value);
        verifyNoMoreInteractions(meterRegistry);
    }

    @ParameterizedTest
    @CsvSource({
        "zero_metric, 0.0",
        "negative_metric, -15.7", 
        "large_metric, 999999.999",
        "'', 15.7",
        "'   ', 8.9",
        "'metric_with_special_chars_123!@#', 99.9",
        "'métrica_con_acentos_ñáéíóú', 50.0",
        "'very_long_metric_name_that_exceeds_normal_length_and_contains_many_characters_for_testing_purposes', 123.456"
    })
    void sendMetric_WithMetricNameAndValue_DifferentValues_ShouldCallMeterRegistryGauge(String metricName, double value) {
        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName, value);
    }

    @ParameterizedTest
    @CsvSource({
        "device_metric, mobile",
        "device_metric, desktop", 
        "device_metric, tablet",
        "device_metric, ''",
        "device_metric, mobile-ios-14.5"
    })
    void sendMetric_WithMetricNameAndDeviceType_DifferentDeviceTypes_ShouldCallMeterRegistryGaugeWithTags(String metricName, String deviceType) {
        // Act
        openTelemetryService.sendMetric(metricName, deviceType);

        // Assert
        verify(meterRegistry, times(1)).gauge(eq(metricName), any(Tags.class), eq(1));
    }

    static Stream<Arguments> pageViewTestData() {
        return Stream.of(
            Arguments.of("page_metric", 25.3, "/home"),
            Arguments.of("page_metric", 0.0, "/about"),
            Arguments.of("page_metric", -5.2, "/contact"),
            Arguments.of("page_metric", 100.0, "/products/electronics/phones?category=smartphone&brand=apple"),
            Arguments.of("page_metric", 10.5, ""),
            Arguments.of("page_metric", 75.8, "/api/v1/users/123?filter=active&sort=name")
        );
    }

    @ParameterizedTest
    @MethodSource("pageViewTestData")
    void sendMetric_WithMetricNameValueAndPageView_DifferentValues_ShouldCallMeterRegistryGaugeWithTags(String metricName, double value, String pageView) {
        // Act
        openTelemetryService.sendMetric(metricName, value, pageView);

        // Assert
        verify(meterRegistry, times(1)).gauge(eq(metricName), any(Tags.class), eq(value));
    }

    @Test
    void sendMetric_WithNullMetricName_ShouldHandleGracefully() {
        // Arrange
        String metricName = null;
        double value = 42.0;

        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(null, value);
    }

    @Test
    void sendMetric_WithNullDeviceType_ShouldHandleGracefully() {
        // Arrange
        String metricName = "device_metric";
        String deviceType = null;

        // Act & Assert
        // This should throw NullPointerException because Tags.of() doesn't accept null values
        assertThrows(NullPointerException.class, () -> openTelemetryService.sendMetric(metricName, deviceType));
    }

    @Test
    void sendMetric_WithNullPageView_ShouldHandleGracefully() {
        // Arrange
        String metricName = "page_metric";
        double value = 30.0;
        String pageView = null;

        // Act & Assert
        // This should throw NullPointerException because Tags.of() doesn't accept null values
        assertThrows(NullPointerException.class, () -> openTelemetryService.sendMetric(metricName, value, pageView));
    }



    @Test
    void sendMetric_WithInfinityValue_ShouldCallMeterRegistryGauge() {
        // Arrange
        String metricName = "infinity_metric";
        double value = Double.POSITIVE_INFINITY;

        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName, value);
    }

    @Test
    void sendMetric_WithNaNValue_ShouldCallMeterRegistryGauge() {
        // Arrange
        String metricName = "nan_metric";
        double value = Double.NaN;

        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName, value);
    }

    @Test
    void sendMetric_WithMaxDoubleValue_ShouldCallMeterRegistryGauge() {
        // Arrange
        String metricName = "max_double_metric";
        double value = Double.MAX_VALUE;

        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName, value);
    }

    @Test
    void sendMetric_WithMinDoubleValue_ShouldCallMeterRegistryGauge() {
        // Arrange
        String metricName = "min_double_metric";
        double value = Double.MIN_VALUE;

        // Act
        openTelemetryService.sendMetric(metricName, value);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName, value);
    }

    @Test
    void sendMetric_AllThreeOverloads_ShouldWorkCorrectly() {
        // Arrange
        String metricName1 = "simple_metric";
        double value1 = 10.0;
        
        String metricName2 = "device_metric";
        String deviceType = "mobile";
        
        String metricName3 = "page_metric";
        double value3 = 25.0;
        String pageView = "/dashboard";

        // Act
        openTelemetryService.sendMetric(metricName1, value1);
        openTelemetryService.sendMetric(metricName2, deviceType);
        openTelemetryService.sendMetric(metricName3, value3, pageView);

        // Assert
        verify(meterRegistry, times(1)).gauge(metricName1, value1);
        verify(meterRegistry, times(1)).gauge(eq(metricName2), any(Tags.class), eq(1));
        verify(meterRegistry, times(1)).gauge(eq(metricName3), any(Tags.class), eq(value3));
        verifyNoMoreInteractions(meterRegistry);
    }
} 