package mchorse.bbs_mod.client;

import mchorse.bbs_mod.graphics.MatrixStack;

/** BBS 2.x world render context: a matrix stack, the partial tick and the world camera. */
public class WorldRenderContext
{
    private final MatrixStack matrices;
    private final float transition;

    public WorldRenderContext(MatrixStack matrices, float transition)
    {
        this.matrices = matrices;
        this.transition = transition;
    }

    public MatrixStack matrixStack()
    {
        return this.matrices;
    }

    public WorldCamera camera()
    {
        return WorldCamera.get();
    }

    public float tickDelta()
    {
        return this.transition;
    }
}
