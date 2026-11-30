package mchorse.bbs_mod.client;

import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.graphics.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * BBS 2.x camera view of the world. Here it is also a regular {@link Camera}, so it can sit in
 * {@code FilmControllerContext.camera}: subclasses (IRLights' light camera) override {@link #getPos()},
 * {@link #getRotation()} and {@link #getInverseViewRotation()}, and {@link #sync()} copies that into the
 * {@link Camera} fields the renderers read.
 */
public class WorldCamera extends Camera
{
    private static final WorldCamera INSTANCE = new WorldCamera();

    private Vec3d pos = Vec3d.ZERO;
    private final Quaternionf rot = new Quaternionf();
    private final Matrix3f inverse = new Matrix3f();
    private float yaw;
    private float pitch;

    public WorldCamera()
    {}

    public static WorldCamera get()
    {
        return INSTANCE;
    }

    /** Whether something other than the player drives the camera; never the case here. */
    public static boolean isControlled()
    {
        return false;
    }

    public static void prepare(float transition)
    {
        capture(transition);
    }

    public static void capture(float transition)
    {
        INSTANCE.refresh(WorldRenderContext.capture(transition).camera());
    }

    public static Entity getOriginalEntity()
    {
        return net.minecraft.client.Minecraft.getMinecraft().getRenderViewEntity();
    }

    public static void reset()
    {}

    /** Takes over the state of an ordinary camera. */
    public WorldCamera refresh(Camera camera)
    {
        if (camera != this)
        {
            this.copy(camera);
        }

        this.pos = new Vec3d(this.position.x, this.position.y, this.position.z);
        this.view.getNormalizedRotation(this.rot);
        this.inverse.set(this.view).invert();

        Vector3f look = this.getLookDirection();

        this.yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
        this.pitch = (float) Math.toDegrees(-Math.asin(Math.max(-1F, Math.min(1F, look.y))));

        return this;
    }

    /** Pushes {@link #getPos()} and {@link #getRotation()} into the {@link Camera} fields. */
    public void sync()
    {
        Vec3d p = this.getPos();

        this.position.set(p.x, p.y, p.z);
        this.view.set(new Matrix4f().rotation(this.getRotation()));
    }

    public Vec3d getPos()
    {
        return this.pos;
    }

    public BlockPos getBlockPos()
    {
        Vec3d p = this.getPos();

        return new BlockPos(p.x, p.y, p.z);
    }

    public float getYaw()
    {
        return this.yaw;
    }

    public float getPitch()
    {
        return this.pitch;
    }

    public Quaternionf getRotation()
    {
        return this.rot;
    }

    public Matrix3f getInverseViewRotation()
    {
        return this.inverse;
    }
}
