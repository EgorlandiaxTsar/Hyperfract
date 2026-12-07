package com.egorgoncharov.hyperfract.rendering.writer;

import java.nio.ByteBuffer;

public class Std140BytesWriter extends AbstractBytesWriter {
    public Std140BytesWriter(ByteBuffer buffer) {
        super(buffer);
    }

    @Override
    public AbstractBytesWriter putFloat(float v) {
        buffer.putFloat(v);
        return this;
    }

    @Override
    public AbstractBytesWriter putInt(int v) {
        buffer.putInt(v);
        return this;
    }

    @Override
    public AbstractBytesWriter putVec2(float x, float y) {
        align(8);
        buffer.putFloat(x).putFloat(y);
        return this;
    }

    @Override
    public AbstractBytesWriter putVec3(float x, float y, float z) {
        align(16);
        buffer.putFloat(x).putFloat(y).putFloat(z);
        buffer.putFloat(0f); // std140 requires 16-byte stride for vec3
        return this;
    }

    @Override
    public AbstractBytesWriter putVec4(float x, float y, float z, float w) {
        align(16);
        buffer.putFloat(x).putFloat(y).putFloat(z).putFloat(w);
        return this;
    }
}
