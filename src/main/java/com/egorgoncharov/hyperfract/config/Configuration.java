package com.egorgoncharov.hyperfract.config;

import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.rendering.palette.AbstractPaletteStrategy;
import com.egorgoncharov.hyperfract.rendering.palette.PaletteSupport;
import com.egorgoncharov.hyperfract.rendering.renderer.Renderer;
import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.egorgoncharov.hyperfract.util.ReflectionUtils;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
@JsonRootName("hyperfract")
@Slf4j
public final class Configuration {
    private int maxFps = 60;
    private Map<String, Map<Integer, Class<? extends Renderer>>> graphicsMapping = new LinkedHashMap<>();
    private Map<String, PaletteConfig> palettes = new LinkedHashMap<>();
    private ControlsConfig controls = new ControlsConfig();

    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static final class PaletteConfig {
        @BoundedClass
        private Class<? extends AbstractPaletteStrategy> strategy;
        private Map<String, String> parameters;
    }

    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static final class ControlsConfig {
        private KeyCombination reset = KeyCombination.parse("R");
        private BidimensionalConfig bidimensional = new BidimensionalConfig();
        private TridimensionalConfig tridimensional = new TridimensionalConfig();
        @BoundedClass
        private Map<Class<? extends Fractal<?>>, Map<String, String>> fractals;
    }
    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static final class BidimensionalConfig {
        private double scrollSensitivity = 1.15;
        private double rotationSensitivity = 1.5;
        private KeyCombination rotateForward = KeyCombination.parse("Q");
        private KeyCombination rotateBackward = KeyCombination.parse("E");
    }
    @Getter
    @Setter
    @JsonNaming(PropertyNamingStrategies.KebabCaseStrategy.class)
    public static final class TridimensionalConfig {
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

    public AbstractPaletteStrategy getConfiguredPalette(Class<? extends Fractal<?>> fractalClass) {
        String paletteName = getFractalConfigurationAttribute(fractalClass, "palette");
        if (paletteName == null || !getPalettes().containsKey(paletteName)) {
            log.warn("Palette not specified or non-existent for fractal {}, defaulting to first available palette", fractalClass);
            AbstractPaletteStrategy fallbackPalette = null;
            for (PaletteConfig candidatePalette : getPalettes().values()) {
                fallbackPalette = buildPaletteStrategy(fractalClass, candidatePalette);
                if (fallbackPalette != null) break;
            }
            if (fallbackPalette == null) log.error("Failed to find any suitable palette for {} fractal", fractalClass);
            return fallbackPalette;
        }
        return buildPaletteStrategy(fractalClass, getPalettes().get(paletteName));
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

    private AbstractPaletteStrategy buildPaletteStrategy(Class<? extends Fractal<?>> fractalClass, PaletteConfig palette) {
        try {
            AbstractPaletteStrategy paletteStrategy = ReflectionUtils.instantiate(palette.getStrategy());
            paletteStrategy.loadConfiguration(palette.getParameters());
            Class<?> viewStateClass = ReflectionUtils.resolveGenericType(fractalClass, Fractal.class);
            if (viewStateClass == null || !PaletteSupport.class.isAssignableFrom(viewStateClass)) return paletteStrategy;
            Class<?> supportedStrategyClass = ReflectionUtils.resolveGenericType(viewStateClass, PaletteSupport.class);
            if (supportedStrategyClass != null && supportedStrategyClass != palette.getStrategy()) {
                log.warn("Fractal {} supports palette strategy {}, but {} was configured, risk of possible unexpected behaviour", fractalClass, supportedStrategyClass, palette.getStrategy());
            }
            return paletteStrategy;
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            log.error("Failed to instantiate {} palette strategy", palette.getStrategy());
            return null;
        }
    }
}
