package com.egorgoncharov.hyperfract.rendering.writer;

import java.nio.ByteBuffer;

public class HlslCbufferBytesWriter extends AbstractBytesWriter {
    public HlslCbufferBytesWriter(ByteBuffer buffer) {
        super(buffer);
    }

    private void alignRegisterBoundary(int byteSize) {
        int offsetInRegister = buffer.position() % 16;
        if (offsetInRegister != 0 && (offsetInRegister + byteSize) > 16) align(16);
    }

    @Override
    public AbstractBytesWriter putFloat(float v) {
        align(4);
        buffer.putFloat(v);
        return this;
    }

    @Override
    public AbstractBytesWriter putInt(int v) {
        align(4);
        buffer.putInt(v);
        return this;
    }

    @Override
    public AbstractBytesWriter putVec2(float x, float y) {
        align(8);
        alignRegisterBoundary(8);
        buffer.putFloat(x).putFloat(y);
        return this;
    }

    @Override
    public AbstractBytesWriter putVec3(float x, float y, float z) {
        align(4);
        alignRegisterBoundary(12);
        buffer.putFloat(x).putFloat(y).putFloat(z);
        return this;
    }

    @Override
    public AbstractBytesWriter putVec4(float x, float y, float z, float w) {
        align(16);
        buffer.putFloat(x).putFloat(y).putFloat(z).putFloat(w);
        return this;
    }
}
