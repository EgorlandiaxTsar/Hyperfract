package com.egorgoncharov.hyperfract.util;

import com.egorgoncharov.hyperfract.exception.DIException;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.nio.file.Path;

public class ReflectionUtils {
    public static <T> T instantiate(Class<?> klass) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        Constructor<?> constructor = klass.getDeclaredConstructor();
        boolean isAccessible = constructor.canAccess(null);
        constructor.setAccessible(true);
        @SuppressWarnings("unchecked") T instance = (T) constructor.newInstance();
        constructor.setAccessible(isAccessible);
        return instance;
    }

    public static void inject(Object target, Field field, Object value) throws DIException {
        boolean isAccessible = field.canAccess(Modifier.isStatic(field.getModifiers()) ? null : target);
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new DIException("Failed to inject " + value.getClass().getCanonicalName() + " to field " + target.getClass().getCanonicalName() + ":" + field.getName());
        } finally {
            field.setAccessible(isAccessible);
        }
    }

    public static String buildClassname(Path root, Path classf, String jpackage) {
        String relativePath = root.relativize(classf).toString();
        String relativeClass = extractCanonicalClassname(relativePath);
        return jpackage.isEmpty() ? relativeClass : jpackage + "." + relativeClass;
    }

    public static String extractCanonicalClassname(String relativePath) {
        return relativePath.substring(0, relativePath.length() - 6).replace(File.separatorChar, '.');
    }
}
