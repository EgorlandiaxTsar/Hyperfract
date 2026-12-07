package com.egorgoncharov.hyperfract.rendering.writer;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.Objects;

public abstract class AbstractBytesWriter {
    protected final ByteBuffer buffer;

    protected AbstractBytesWriter(ByteBuffer buffer) {
        this.buffer = Objects.requireNonNull(buffer, "Target ByteBuffer cannot be null");
    }

    public void reset() {
        buffer.clear();
    }

    public int bytesWritten() {
        return buffer.position();
    }

    protected void align(int boundary) {
        int rem = buffer.position() % boundary;
        if (rem != 0) buffer.position(buffer.position() + (boundary - rem));
    }

    public AbstractBytesWriter putBigDouble(BigDecimal value) {
        float hi = value.floatValue();
        float lo = value.subtract(BigDecimal.valueOf(hi)).floatValue();
        return putVec2(hi, lo); // Delegates to each backend's aligned putVec2!
    }

    public abstract AbstractBytesWriter putFloat(float v);

    public abstract AbstractBytesWriter putInt(int v);

    public abstract AbstractBytesWriter putVec2(float x, float y);

    public abstract AbstractBytesWriter putVec3(float x, float y, float z);

    public abstract AbstractBytesWriter putVec4(float x, float y, float z, float w);
}
