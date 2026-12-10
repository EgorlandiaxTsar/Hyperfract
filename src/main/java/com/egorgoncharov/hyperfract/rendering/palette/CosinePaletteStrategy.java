package com.egorgoncharov.hyperfract.rendering.palette;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Map;
import java.util.function.Function;

@Slf4j
@Getter
public class CosinePaletteStrategy extends AbstractPaletteStrategy {
    protected static final String A_KEY = "a";
    protected static final String B_KEY = "b";
    protected static final String C_KEY = "c";
    protected static final String D_KEY = "d";
    protected static final String GAMMA_KEY = "gamma";
    protected static final String CYCLE_SPEED_KEY = "cycle-speed";

    protected Vector3fc a = new Vector3f();
    protected Vector3fc b = new Vector3f();
    protected Vector3fc c = new Vector3f();
    protected Vector3fc d = new Vector3f();
    protected float gamma = 0f;
    protected float cycleSpeed = 0f;

    public CosinePaletteStrategy() {
    }

    public CosinePaletteStrategy(Vector3fc a, Vector3fc b, Vector3fc c, Vector3fc d, float gamma, float cycleSpeed) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.gamma = gamma;
        this.cycleSpeed = cycleSpeed;
    }

    public CosinePaletteStrategy(Map<String, String> attributes) {
        super(attributes);
    }

    @Override
    public void dumpBytes(AbstractBytesWriter writer) {
        writer.putVec4(a.x(), a.y(), a.z(), gamma)
                .putVec4(b.x(), b.y(), b.z(), cycleSpeed)
                .putVec3(c.x(), c.y(), c.z())
                .putVec3(d.x(), d.y(), d.z());
    }

    @Override
    public void loadConfiguration(Map<String, String> attributes) {
        if (attributes == null) {
            log.warn("Null attributes passed as configuration for {}", getClass());
            return;
        }
        int a = safeParseInt(attributes, A_KEY, 0), b = safeParseInt(attributes, B_KEY, 0), c = safeParseInt(attributes, C_KEY, 0), d = safeParseInt(attributes, D_KEY, 0);
        this.a = new Vector3f(((a >> 16) & 0xFF) / 255f, ((a >> 8) & 0xFF) / 255f, (a & 0xFF) / 255f);
        this.b = new Vector3f(((b >> 16) & 0xFF) / 255f, ((b >> 8) & 0xFF) / 255f, (b & 0xFF) / 255f);
        this.c = new Vector3f(((c >> 16) & 0xFF) / 255f, ((c >> 8) & 0xFF) / 255f, (c & 0xFF) / 255f);
        this.d = new Vector3f(((d >> 16) & 0xFF) / 255f, ((d >> 8) & 0xFF) / 255f, (d & 0xFF) / 255f);
        this.gamma = safeParseFloat(attributes, GAMMA_KEY, 0f);
        this.cycleSpeed = safeParseFloat(attributes, CYCLE_SPEED_KEY, 0f);
    }

    protected int safeParseInt(Map<String, String> attributes, String key, int fallback) {
        return safeParse(attributes, key, Integer::decode, fallback);
    }

    protected float safeParseFloat(Map<String, String> attributes, String key, float fallback) {
        return safeParse(attributes, key, Float::parseFloat, fallback);
    }

    protected <T> T safeParse(Map<String, String> attributes, String key, Function<String, T> transform, T fallback) {
        try {
            return transform.apply(attributes.get(key));
        } catch (Exception e) {
            log.warn("Failed to parse {} parameter of configuration for {}, defaulting to {}", key, getClass(), fallback);
            return fallback;
        }
    }
}
