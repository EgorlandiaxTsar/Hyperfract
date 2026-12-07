package com.egorgoncharov.hyperfract.rendering.state;

import com.egorgoncharov.hyperfract.rendering.writer.AbstractBytesWriter;


public interface ViewState {
    void dumpBytes(AbstractBytesWriter writer);
}
