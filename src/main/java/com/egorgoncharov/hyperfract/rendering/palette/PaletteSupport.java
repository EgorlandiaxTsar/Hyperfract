package com.egorgoncharov.hyperfract.rendering.palette;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;

public interface PaletteSupport<T extends AbstractPaletteStrategy> {
    T getPalette();

    default void dumpPaletteBytes(AbstractBytesWriter writer) {
        getPalette().dumpBytes(writer);
    }
}
