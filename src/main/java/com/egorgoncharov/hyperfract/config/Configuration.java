package com.egorgoncharov.hyperfract.config;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.rendering.renderer.Renderer;
import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonRootName("hyperfract")
@Slf4j
public class Configuration {
    private Map<String, Map<Integer, Class<? extends Renderer>>> graphicsMapping = new LinkedHashMap<>();
    private ControlsConfig controls = new ControlsConfig();

    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static class ControlsConfig {

        private KeyCombination reset = KeyCombination.parse("R");
        private BidimensionalConfig bidimensional = new BidimensionalConfig();
        private TridimensionalConfig tridimensional = new TridimensionalConfig();
        @BoundedClass
        private Map<Class<? extends Fractal<?>>, Map<String, String>> fractals;
    }
    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static class BidimensionalConfig {

        private double scrollSensitivity = 1.15;
        private double rotationSensitivity = 1.5;
        private KeyCombination rotateForward = KeyCombination.parse("Q");
        private KeyCombination rotateBackward = KeyCombination.parse("E");
    }
    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static class TridimensionalConfig {

        private double sensitivity = 0.003;
        private double scrollSensitivity = 0.1;
        private double rollSpeed = 1.5;
        private double movementSpeed = 2.5;
        private KeyCombination forward = KeyCombination.parse("W");
        private KeyCombination backward = KeyCombination.parse("S");
        private KeyCombination left = KeyCombination.parse("A");
        private KeyCombination right = KeyCombination.parse("D");
        private KeyCombination up = KeyCombination.parse("Space");
        private KeyCombination down = KeyCombination.parse("Shift");
        private KeyCombination speedModifier = KeyCombination.parse("V");
        private KeyCombination fovModifier = KeyCombination.parse("F");
    }

    public static <V> Function<Throwable, V> reportMalformedConfigurationKey(String configurationKey, V def) {
        return (e) -> {
            log.warn("Malformed value was passed to fractal configuration key {}", configurationKey, e);
            return def;
        };
    }

    public String getFractalConfigurationAttribute(Class<? extends Fractal<?>> fractalClass, String key) {
        return getControls().getFractals() == null || !getControls().getFractals().containsKey(fractalClass) ? null : getControls().getFractals().get(fractalClass).get(key);
    }

    public <T> T getFractalConfigurationAttribute(Class<? extends Fractal<?>> fractalClass, String key, Function<String, T> transform, Function<Throwable, T> handleError) {
        try {
            return transform.apply(getFractalConfigurationAttribute(fractalClass, key));
        } catch (Exception e) {
            if (handleError == null) throw e;
            return handleError.apply(e);
        }
    }

    public <T> T getFractalConfigurationAttribute(Class<? extends Fractal<?>> fractalClass, String key, Function<String, T> transform) {
        return getFractalConfigurationAttribute(fractalClass, key, transform, null);
    }
}



