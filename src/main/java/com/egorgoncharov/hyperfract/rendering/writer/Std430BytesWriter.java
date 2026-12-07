package com.egorgoncharov.hyperfract.rendering.writer;

import java.nio.ByteBuffer;

public class Std430BytesWriter extends Std140BytesWriter {
    public Std430BytesWriter(ByteBuffer buffer) {
        super(buffer);
    }

    @Override
    public AbstractBytesWriter putVec3(float x, float y, float z) {
        align(16);
        buffer.putFloat(x).putFloat(y).putFloat(z);
        return this;
    }
}
