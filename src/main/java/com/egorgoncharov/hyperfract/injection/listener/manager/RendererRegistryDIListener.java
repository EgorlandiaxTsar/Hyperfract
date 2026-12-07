package com.egorgoncharov.hyperfract.injection.listener.manager;

import com.egorgoncharov.hyperfract.compatibility.HostEnvironment;
import com.egorgoncharov.hyperfract.exception.DIException;
import com.egorgoncharov.hyperfract.injection.AbstractDIManager;
import com.egorgoncharov.hyperfract.injection.annotation.Renderers;
import com.egorgoncharov.hyperfract.rendering.renderer.Renderer;
import com.egorgoncharov.hyperfract.util.ErrorCollector;
import com.egorgoncharov.hyperfract.util.ReflectionUtils;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
public class RendererRegistryDIListener extends AbstractEntityManagerDIListener {
    private final List<Renderer> renderers = new CopyOnWriteArrayList<>();

    public RendererRegistryDIListener() {
        super(Renderer.class, List.class, com.egorgoncharov.hyperfract.injection.annotation.Renderer.class, Renderers.class);
    }

    public List<Renderer> getRenderers() {
        return List.copyOf(renderers);
    }

    @Override
    protected void entityCreationHandler(Class<?> klass, AbstractDIManager container) throws DIException {
        try {
            Renderer instance = ReflectionUtils.instantiate(klass);
            renderers.add(instance); // Safe to cast due to previous checks
            @SuppressWarnings("unchecked") Class<Renderer> rendererClass = (Class<Renderer>) klass;
            container.makeSingleton(rendererClass, instance);
            log.debug("Created {} renderer", klass);
            if (!instance.isSupported()) log.warn("Renderer {} is not supported on {}", klass.getSimpleName(), HostEnvironment.summary());
        } catch (NoSuchMethodException e) {
            throw new DIException(klass.getCanonicalName() + ", a " + getEntityMarker().getCanonicalName() + "-annotated class, must have a no-args constructor", e);
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new DIException("Failed to instantiate " + klass.getCanonicalName() + ", annotated with " + getEntityMarker().getCanonicalName(), e);
        }
    }

    @Override
    protected void entityRegistryInjectionHandler(Object instance, Field field, AbstractDIManager container, ErrorCollector<DIException> errorCollector) {
        Class<?> rendererType = resolveRendererType(field);
        List<Renderer> renderers = this.renderers.stream().filter(renderer -> rendererType.isAssignableFrom(renderer.getClass())).toList();
        errorCollector.run(() -> ReflectionUtils.inject(instance, field, renderers));
    }

    private Class<?> resolveRendererType(Field field) {
        if (field.getGenericType() instanceof ParameterizedType parameterizedType) {
            Type[] typeArgs = parameterizedType.getActualTypeArguments();
            if (typeArgs.length == 1 && typeArgs[0] instanceof Class<?> rendererClass) return rendererClass;
        }
        return Object.class;
    }
}
