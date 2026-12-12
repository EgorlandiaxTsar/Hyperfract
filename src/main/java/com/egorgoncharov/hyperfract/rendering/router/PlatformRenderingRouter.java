package com.egorgoncharov.hyperfract.rendering.router;

import com.egorgoncharov.hyperfract.compatibility.HostEnvironment;
import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.exception.PlatformUnsupportedException;
import com.egorgoncharov.hyperfract.exception.RendererException;
import com.egorgoncharov.hyperfract.injection.annotation.InjectConfiguration;
import com.egorgoncharov.hyperfract.rendering.renderer.Renderer;
import lombok.extern.slf4j.Slf4j;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class PlatformRenderingRouter extends AbstractRenderingRouter {
    @InjectConfiguration
    protected Configuration configuration;

    @Override
    protected Renderer routingStrategy() throws PlatformUnsupportedException {
        Objects.requireNonNull(configuration, "Configuration was not injected into " + getClass());
        Objects.requireNonNull(renderers, "List<Renderer> were not injected into " + getClass());
        String os = HostEnvironment.currentOs().name().toLowerCase().replace("_", "");
        log.debug("Routing renderer with {} strategy, user OS: {}", getClass(), os);
        Iterator<Class<? extends Renderer>> prioritySortedRenderers;
        if (!configuration.getGraphicsMapping().containsKey(os)) {
            log.warn("No configuration found for host OS '{}'. Supported OSes are: Windows ('windows'), macOS ('osx'), Linux ('linux'), FreeBSD ('freebsd') and Solaris ('solaris'), make sure to list your OS graphics mapping in the configuration file to prevent unexpected behaviour. Trying all available renderers in order until one fits.", os);
            prioritySortedRenderers = renderers.stream()
                    .<Class<? extends Renderer>>map(Renderer::getClass)
                    .toList()
                    .iterator();
        } else {
            prioritySortedRenderers = configuration.getGraphicsMapping().get(os)
                    .entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByKey())
                    .<Class<? extends Renderer>>map(Map.Entry::getValue)
                    .toList()
                    .iterator();
        }
        Renderer renderer = null;
        while (renderer == null && prioritySortedRenderers.hasNext()) {
            Class<? extends Renderer> nextRenderer = prioritySortedRenderers.next();
            log.debug("Inspecting candidate renderer: {}", nextRenderer);
            try {
                renderer = renderers.stream().filter(r -> r.getClass() == nextRenderer).findFirst().orElse(null);
                if (renderer == null) {
                    log.warn("Failed to find {} renderer in managed singleton instances", nextRenderer);
                    continue;
                }
                log.trace("{}: [1/3] instantiation check pass", nextRenderer);
                renderer.throwOnUnsupported();
                log.trace("{}: [2/3] platform support check pass", nextRenderer);
                renderer.init();
                log.trace("{}: [3/3] initialization check pass", nextRenderer);
                log.info("Renderer {}: all checks passed, choosing as current renderer", nextRenderer);
            } catch (PlatformUnsupportedException e) {
                log.warn("Failed to instantiate {} renderer: platform unsupported", nextRenderer, e);
                renderer = null;
            } catch (RendererException e) {
                log.warn("Failed to initialize {} renderer", nextRenderer, e);
                renderer = null;
            }
        }
        if (renderer == null) throw new PlatformUnsupportedException("No available renderers found for host platform.");
        return renderer;
    }
}
