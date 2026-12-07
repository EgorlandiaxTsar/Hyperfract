package com.egorgoncharov.hyperfract.config;

import com.egorgoncharov.hyperfract.config.deserialize.ContextualBoundedClassDeserializer;
import com.egorgoncharov.hyperfract.config.deserialize.ContextualBoundedClassKeyDeserializer;
import com.egorgoncharov.hyperfract.config.deserialize.KeyCombinationDeserializer;
import com.egorgoncharov.hyperfract.config.serialize.KeyCombinationSerializer;
import com.egorgoncharov.hyperfract.util.KeyCombination;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.fasterxml.jackson.databind.module.SimpleModule;

public class JacksonConfigurationModule extends SimpleModule {
    public JacksonConfigurationModule() {
        super("ParsingConfigurationModule");
        addDeserializer(KeyCombination.class, new KeyCombinationDeserializer());
        addSerializer(KeyCombination.class, new KeyCombinationSerializer());
    }

    @Override
    public void setupModule(SetupContext context) {
        super.setupModule(context);
        context.insertAnnotationIntrospector(new JacksonAnnotationIntrospector() {
            @Override
            public Object findKeyDeserializer(Annotated a) {
                if (a.hasAnnotation(BoundedClass.class)) return ContextualBoundedClassKeyDeserializer.class;
                return super.findKeyDeserializer(a);
            }

            @Override
            public Object findDeserializer(Annotated a) {
                if (a.hasAnnotation(BoundedClass.class) && a.getRawType() == Class.class) return ContextualBoundedClassDeserializer.class;
                return super.findDeserializer(a);
            }

            @Override
            public Object findContentDeserializer(Annotated a) {
                if (a.hasAnnotation(BoundedClass.class)) {
                    JavaType leafContent = unwrapLeafContentType(a.getType());
                    if (leafContent != null && leafContent.getRawClass() == Class.class) return ContextualBoundedClassDeserializer.class;
                }
                return super.findContentDeserializer(a);
            }

            @Override
            public JavaType refineDeserializationType(com.fasterxml.jackson.databind.cfg.MapperConfig<?> configuration, Annotated a, JavaType baseType) throws com.fasterxml.jackson.databind.JsonMappingException {
                if (a.hasAnnotation(BoundedClass.class) && baseType.isMapLikeType()) return attachLeafContentDeserializer(baseType);
                return super.refineDeserializationType(configuration, a, baseType);
            }
        });
    }

    private static JavaType unwrapLeafContentType(JavaType type) {
        JavaType current = type;
        while (current != null && current.isContainerType()) current = current.getContentType();
        return current;
    }

    private static JavaType attachLeafContentDeserializer(JavaType type) {
        if (!type.isContainerType()) {
            if (type.getRawClass() == Class.class) return type.withValueHandler(new ContextualBoundedClassDeserializer());
            return type;
        }
        JavaType updatedContent = attachLeafContentDeserializer(type.getContentType());
        return type.withContentType(updatedContent);
    }
}
