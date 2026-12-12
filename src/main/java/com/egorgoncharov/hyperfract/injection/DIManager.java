package com.egorgoncharov.hyperfract.injection;

import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.injection.listener.DIListener;
import com.egorgoncharov.hyperfract.util.ErrorCollector;
import com.egorgoncharov.hyperfract.util.ReflectionUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

@Slf4j
public class DIManager extends AbstractDIManager {
    @Override
    protected void scan(String root) throws DIException {
        log.info("Scanning {} package for DI components", root);
        List<Class<?>> classes;
        try {
            classes = discoverClasses(root);
        } catch (IOException | URISyntaxException | ClassNotFoundException e) {
            throw new DIException("Exception during discovery phase occurred", e);
        }
        log.debug("Discovered {} classes in {}", classes.size(), root);
        try (ErrorCollector<DIException> errors = new ErrorCollector<>()) {
            log.debug("Notifying discovery listeners");
            classes.parallelStream().forEach(klass -> {
                for (DIListener listener : listeners) {
                    errors.run(() -> listener.onDiscover(klass, this));
                }
            });
            log.debug("Notifying wiring listeners");
            instances.parallelStream().forEach(instance -> errors.run(() -> wire(instance)));
        }
    }

    protected List<Class<?>> discoverClasses(String root) throws URISyntaxException, IOException, ClassNotFoundException {
        final ClassLoader contextLoader = Thread.currentThread().getContextClassLoader() == null ? getClass().getClassLoader() : Thread.currentThread().getContextClassLoader();
        log.debug("Selected ClassLoader for {}: {}", root, contextLoader.getName());
        String path = root.replace('.', '/');
        Enumeration<URL> resources = contextLoader.getResources(path);
        List<Class<?>> results = new ArrayList<>();
        while (resources.hasMoreElements()) {
            URL resource = resources.nextElement();
            if (resource.getProtocol().equals("file")) {
                File directory = Paths.get(resource.toURI()).toFile();
                if (directory.exists()) {
                    results.addAll(scanDirectory(directory, root, contextLoader));
                }
            } else if (resource.getProtocol().equals("jar")) { // Production JAR archive, not ./target folder
                results.addAll(scanJar(resource, path, contextLoader));
            }
        }
        return results.stream().distinct().toList();
    }

    protected List<Class<?>> scanDirectory(File directory, String jpackage, final ClassLoader contextLoader) throws ClassNotFoundException, IOException {
        Path root = directory.toPath();
        if (!Files.isDirectory(root)) return Collections.emptyList();
        log.debug("Scanning internal {} package ({})", jpackage, directory);
        try (Stream<Path> paths = Files.walk(root); ErrorCollector<ClassNotFoundException> errors = new ErrorCollector<>()) {
            List<Class<?>> classes = paths.
                    parallel()
                    .filter(Files::isRegularFile)
                    .filter(Files::isReadable)
                    .filter(path -> path.toString().endsWith(".class"))
                    .<Class<?>>map(path -> errors.collect(() -> {
                        String classname = ReflectionUtils.buildClassname(root, path, jpackage);
                        log.trace("Discovered {}", classname);
                        return Class.forName(classname, false, contextLoader);
                    }))
                    .filter(Objects::nonNull)
                    .unordered()
                    .distinct()
                    .toList();
            log.debug("Discovered {} classnames in {} package ({} directory)", classes.size(), jpackage, directory);
            return classes;
        }
    }

    protected List<Class<?>> scanJar(URL jar, String jpackage, final ClassLoader contextLoader) throws IOException, ClassNotFoundException {
        log.debug("Scanning {} inside JAR archive ({})", jpackage, jar);
        JarURLConnection connection = (JarURLConnection) jar.openConnection();
        connection.setUseCaches(false);
        try (JarFile jarFile = connection.getJarFile(); ErrorCollector<ClassNotFoundException> errors = new ErrorCollector<>()) {
            String prefix = jpackage.endsWith("/") ? jpackage : jpackage + "/";
            List<Class<?>> classes = jarFile.stream()
                    .parallel()
                    .filter(entry -> !entry.isDirectory())
                    .map(JarEntry::getName)
                    .filter(name -> name.startsWith(prefix) && name.endsWith(".class"))
                    .<Class<?>>map(name -> errors.collect(() -> {
                        String classname = ReflectionUtils.extractCanonicalClassname(name);
                        log.trace("Discovered {}", classname);
                        return Class.forName(classname, false, contextLoader);
                    }))
                    .filter(Objects::nonNull)
                    .unordered()
                    .distinct()
                    .toList();
            log.debug("Discovered {} classnames in {} package ({} JAR)", classes.size(), jpackage, jar);
            return classes;
        }
    }
}
