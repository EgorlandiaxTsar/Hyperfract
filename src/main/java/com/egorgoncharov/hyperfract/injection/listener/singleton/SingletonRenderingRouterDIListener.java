package com.egorgoncharov.hyperfract.injection.listener.singleton;

import com.egorgoncharov.hyperfract.injection.annotation.RenderingRouter;
import com.egorgoncharov.hyperfract.rendering.router.AbstractRenderingRouter;

public class SingletonRenderingRouterDIListener extends AbstractSingletonDIListener {
    public SingletonRenderingRouterDIListener() {
        super(AbstractRenderingRouter.class, RenderingRouter.class);
    }
}
