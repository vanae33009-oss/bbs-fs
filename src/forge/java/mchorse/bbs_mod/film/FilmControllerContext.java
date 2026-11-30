package mchorse.bbs_mod.film;

import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.colors.Colors;
import org.joml.Matrix4f;
import mchorse.bbs_mod.graphics.WorldRenderContext;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.graphics.MatrixStack;

import java.util.Map;

public class FilmControllerContext
{
    public final static FilmControllerContext instance = new FilmControllerContext();

    /** The film's entities keyed by their replay's stable id, in replay-list order. */
    public Map<String, IEntity> entities;
    public IEntity entity;
    public Replay replay;
    /** A {@link Camera} that also answers the BBS 2.x world camera API (what IRLights' shadow pass swaps in). */
    public mchorse.bbs_mod.client.WorldCamera camera;
    private final mchorse.bbs_mod.client.WorldCamera cameraHolder = new mchorse.bbs_mod.client.WorldCamera();
    public MatrixStack stack;
    public StencilMap map;

    public float transition;
    public int color;
    public float shadowRadius;

    /** What the gizmo is on this frame — bone, anchor or the replay's own placement — and
     *  the frame it is placed and drawn in. ONE field for the whole cascade: the passes that
     *  draw the gizmo and the pass that picks it are built from the same answer, so a target
     *  cannot reach one of them and not the other. {@link FilmTarget#NONE} draws nothing. */
    public FilmTarget gizmoTarget = FilmTarget.NONE;

    /** The film camera's world&rarr;camera rotation, used to reorient the gizmo. */
    public Matrix4f gizmoView;

    /** Final display height in UI pixels, even when the scene uses a larger framebuffer. */
    public float gizmoViewportHeight;

    public String bone2;

    /** The preview axes' frame; always LOCAL today — the preview shows the bone's own axes. */
    public TransformSpace space2 = TransformSpace.LOCAL;

    public String nameTag = "";
    public boolean relative;

    private FilmControllerContext()
    {}

    private void reset()
    {
        this.map = null;
        this.shadowRadius = 0F;
        this.color = Colors.WHITE;
        this.gizmoTarget = FilmTarget.NONE;
        this.gizmoView = null;
        this.gizmoViewportHeight = 0F;
        this.bone2 = null;
        this.space2 = TransformSpace.LOCAL;
        this.nameTag = "";
        this.relative = false;
    }

    public FilmControllerContext setup(Map<String, IEntity> entities, IEntity entity, Replay replay, WorldRenderContext context)
    {
        this.reset();

        this.entities = entities;
        this.entity = entity;
        this.replay = replay;
        this.camera = this.wrap(context.camera());
        this.stack = context.matrixStack();
        this.transition = context.tickDelta();

        return this;
    }

    public FilmControllerContext setup(Map<String, IEntity> entities, IEntity entity, Replay replay, Camera camera, MatrixStack stack, float transition)
    {
        this.reset();

        this.entities = entities;
        this.entity = entity;
        this.replay = replay;
        this.camera = this.wrap(camera);
        this.stack = stack;
        this.transition = transition;

        return this;
    }

    /** BBS 2.x API: the same setup, with entities keyed by replay index (turned back into replay ids) and a BBS 2.x render context. */
    public FilmControllerContext setup(io.netty.util.collection.IntObjectMap<IEntity> entities, IEntity entity, Replay replay, mchorse.bbs_mod.client.WorldRenderContext context)
    {
        Map<String, IEntity> map = new java.util.LinkedHashMap<>();

        if (entities != null)
        {
            for (io.netty.util.collection.IntObjectMap.PrimitiveEntry<IEntity> pair : entities.entries())
            {
                map.put(mchorse.bbs_mod.forge.compat.IrlCompat.idOf(pair.key()), pair.value());
            }
        }

        this.reset();

        this.entities = map;
        this.entity = entity;
        this.replay = replay;
        this.camera = context.camera();
        this.stack = context.matrixStack();
        this.transition = context.tickDelta();

        return this;
    }

    private mchorse.bbs_mod.client.WorldCamera wrap(Camera camera)
    {
        if (camera instanceof mchorse.bbs_mod.client.WorldCamera)
        {
            return (mchorse.bbs_mod.client.WorldCamera) camera;
        }

        return camera == null ? null : this.cameraHolder.refresh(camera);
    }

    public FilmControllerContext transition(float transition)
    {
        this.transition = transition;

        return this;
    }

    public FilmControllerContext stencil(StencilMap map)
    {
        this.map = map;

        return this;
    }

    public FilmControllerContext shadow(boolean shadow, float shadowRadius)
    {
        this.shadowRadius = shadow ? shadowRadius : 0F;

        return this;
    }

    public FilmControllerContext shadow(float shadowRadius)
    {
        this.shadowRadius = shadowRadius;

        return this;
    }

    public FilmControllerContext color(int overlayColor)
    {
        this.color = overlayColor;

        return this;
    }

    /** What the gizmo edits and the frame it is edited in, as one answer. */
    public FilmControllerContext gizmoTarget(FilmTarget target)
    {
        this.gizmoTarget = target == null ? FilmTarget.NONE : target;

        return this;
    }

    /** The film camera's view rotation, needed to reorient the gizmo. */
    public FilmControllerContext gizmoView(Matrix4f view)
    {
        this.gizmoView = view;

        return this;
    }

    public FilmControllerContext gizmoViewportHeight(float height)
    {
        this.gizmoViewportHeight = height;

        return this;
    }

    public FilmControllerContext bone2(String bone, TransformSpace space)
    {
        this.bone2 = bone;
        this.space2 = space == null ? TransformSpace.LOCAL : space;

        return this;
    }

    public FilmControllerContext nameTag(String nameTag)
    {
        this.nameTag = nameTag;

        return this;
    }

    public FilmControllerContext relative(boolean relative)
    {
        this.relative = relative;

        return this;
    }
}