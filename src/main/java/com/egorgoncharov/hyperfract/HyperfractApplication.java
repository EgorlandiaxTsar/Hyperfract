package com.egorgoncharov.hyperfract;

import com.egorgoncharov.hyperfract.config.Configuration;
import com.egorgoncharov.hyperfract.config.JacksonConfigurationModule;
import com.egorgoncharov.hyperfract.fractal.Fractal;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;
import com.egorgoncharov.hyperfract.injection.DIManager;
import com.egorgoncharov.hyperfract.injection.listener.manager.EventsResolverRegistryDIListener;
import com.egorgoncharov.hyperfract.injection.listener.manager.RendererRegistryDIListener;
import com.egorgoncharov.hyperfract.injection.listener.singleton.SingletonConfigurationDIListener;
import com.egorgoncharov.hyperfract.injection.listener.singleton.SingletonGlfwPointerDIListener;
import com.egorgoncharov.hyperfract.injection.listener.singleton.SingletonRenderingRouterDIListener;
import com.egorgoncharov.hyperfract.rendering.router.AbstractRenderingRouter;
import com.egorgoncharov.hyperfract.rendering.router.PlatformRenderingRouter;
import com.egorgoncharov.hyperfract.window.GlfwPointer;
import com.egorgoncharov.hyperfract.window.event.router.EventsResolverRouter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.extern.slf4j.Slf4j;
import org.lwjgl.glfw.GLFWErrorCallback;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.lwjgl.glfw.GLFW.*;

@Slf4j
public class HyperfractApplication {
    private static final String DEFAULT_CONFIG_RESOURCE = "/hyperfract.yaml";
    private static final int DEFAULT_WIDTH = 1280;
    private static final int DEFAULT_HEIGHT = 720;

    public static void run(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> log.error("Fatal uncaught exception on thread [{}]", thread.getName(), throwable));

        log.info("Starting Hyperfract Engine...");
        GLFWErrorCallback errorCallback = null;
        GlfwPointer glfwPointer = null;
        AbstractRenderingRouter renderingRouter = null;
        try {
            // 1. Load YAML Configuration
            Configuration configuration = loadConfiguration(args);
            log.info("Configuration loaded ({} fractals mapped)", configuration.getControls().getFractals().size());

            // 2. Initialize GLFW & Window
            errorCallback = GLFWErrorCallback.create((error, description) -> log.error("GLFW Error [{}]: {}", error, GLFWErrorCallback.getDescription(description))).set();

            if (!glfwInit()) throw new IllegalStateException("Failed to initialize GLFW");
            glfwDefaultWindowHints();
            glfwWindowHint(GLFW_CLIENT_API, GLFW_NO_API);
            glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);

            long windowHandle = glfwCreateWindow(DEFAULT_WIDTH, DEFAULT_HEIGHT, "Hyperfract", 0L, 0L);
            if (windowHandle == 0L) throw new IllegalStateException("Failed to create GLFW window");
            glfwPointer = new GlfwPointer(windowHandle);
            log.info("GLFW window created ({}x{}, handle={})", DEFAULT_WIDTH, DEFAULT_HEIGHT, windowHandle);

            // 3. Bootstrap DI Manager & Core Singletons
            AbstractDIManager di = new DIManager();
            EventsResolverRouter eventsRouter = new EventsResolverRouter(di);
            renderingRouter = new PlatformRenderingRouter();

            di.makeSingleton(Configuration.class, configuration);
            di.makeSingleton(GlfwPointer.class, glfwPointer);
            di.makeSingleton(EventsResolverRouter.class, eventsRouter);
            di.makeSingleton(AbstractRenderingRouter.class, renderingRouter);

            // 4. Register DI Listeners (Discovery first, Field Injection second) & Scan Classpath
            di.addListener(new SingletonConfigurationDIListener(), 0);
            di.addListener(new SingletonRenderingRouterDIListener(), 1);
            di.addListener(new SingletonGlfwPointerDIListener(), 2);
            di.addListener(new RendererRegistryDIListener(), 3);
            di.addListener(new EventsResolverRegistryDIListener(), 4);

            log.debug("Scanning classpath under {}", HyperfractApplication.class.getPackageName());
            di.scan(HyperfractApplication.class);

            // 5. Initialize Rendering & Input Routers
            renderingRouter.initialize();
            eventsRouter.initialize();
            log.info("RenderingRouter and EventsResolverRouter initialized");

            // 6. Activate Default Startup Fractal (first entry in YAML fractal-mapping)
            Class<? extends Fractal<?>> initialFractalClass = configuration.getControls().getFractals()
                    .keySet()
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No fractals mapped in configuration under hyperfract.controls.fractal-mapping"));

            log.info("Activating initial fractal: {}", initialFractalClass.getSimpleName());
            eventsRouter.switchFractal(initialFractalClass);

            // 7. Main Event & Render Loop
            double lastFrameTime = glfwGetTime();
            while (!glfwWindowShouldClose(windowHandle)) {
                double now = glfwGetTime();
                float deltaTime = (float) (now - lastFrameTime);
                lastFrameTime = now;
                glfwPollEvents();
                eventsRouter.tick(deltaTime);
                if (MainThreadDispatcher.hasPendingTasks()) {
                    glfwPollEvents();
                } else {
                    glfwWaitEventsTimeout(0.016); // Never sleep longer than 16ms even if an empty event is coalesced by macOS!
                }
                MainThreadDispatcher.drainQueue();
            }

            log.info("Window close requested, shutting down...");
        } catch (Exception e) {
            log.error("Fatal error during Hyperfract execution", e);
        } finally {
            // 8. Graceful Shutdown
            if (renderingRouter != null) renderingRouter.destroy();
            if (glfwPointer != null) glfwDestroyWindow(glfwPointer.pointer());
            if (errorCallback != null) errorCallback.free();
            glfwTerminate();
            log.info("Hyperfract shutdown complete");
        }
    }

    private static Configuration loadConfiguration(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory())
                .registerModule(new JacksonConfigurationModule())
                .enable(DeserializationFeature.UNWRAP_ROOT_VALUE);

        for (String arg : args) {
            if (arg.startsWith("--config=")) {
                Path customPath = Path.of(arg.substring("--config=".length()));
                if (Files.exists(customPath)) {
                    log.info("Loading external configuration from {}", customPath);
                    try (InputStream in = new FileInputStream(customPath.toFile())) {
                        return mapper.readValue(in, Configuration.class);
                    }
                } else {
                    log.warn("Custom config file {} not found, falling back to classpath resource", customPath);
                }
            }
        }

        try (InputStream in = HyperfractApplication.class.getResourceAsStream(DEFAULT_CONFIG_RESOURCE)) {
            if (in == null) {
                log.warn("Default {} not found on classpath, using hardcoded defaults", DEFAULT_CONFIG_RESOURCE);
                return new Configuration();
            }
            log.info("Loading classpath configuration from {}", DEFAULT_CONFIG_RESOURCE);
            return mapper.readValue(in, Configuration.class);
        }
    }
}
