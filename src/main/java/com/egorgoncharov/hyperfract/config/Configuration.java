package com.egorgoncharov.hyperfract.config;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.rendering.renderer.Renderer;
import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonRootName("hyperfract")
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
}

