package mchorse.bbs_mod.forms.renderers.utils;

import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.renderers.FormRenderer;

/** BBS 2.x per-frame cache of {@link MatrixCache}s. Here every call just collects afresh. */
public final class FrameMatrixCache
{
    private FrameMatrixCache()
    {}

    public static void begin()
    {}

    public static void end()
    {}

    public static MatrixCache collect(FormRenderer renderer, IEntity entity, float transition)
    {
        return renderer.collectMatrices(entity, transition);
    }
}
