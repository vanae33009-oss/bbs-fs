package mchorse.bbs_mod.forge.compat;

import io.netty.util.collection.IntObjectHashMap;
import io.netty.util.collection.IntObjectMap;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.FilmControllerContext;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * Targets of the rewrites done by {@link mchorse.bbs_mod.forge.core.BBSAddonCompatTransformer}: BBS 2.x keyed entities
 * and anchors by replay index, BBS FS keys them by stable replay id.
 */
public final class IrlCompat
{
    /** Replay ids by the indices {@link #entities(Object)} handed out last, so index keys can be turned back. */
    private static final java.util.Map<Integer, String> INDEX_IDS = new java.util.HashMap<>();

    private IrlCompat()
    {}

    /** The replay id behind an index {@link #entities(Object)} gave out, or the index itself as text. */
    public static String idOf(int index)
    {
        String id = INDEX_IDS.get(index);

        return id == null ? String.valueOf(index) : id;
    }

    /** The film's entities by replay index, as BBS 2.x handed them out. */
    @SuppressWarnings("unchecked")
    public static IntObjectMap<IEntity> entities(Object controller)
    {
        IntObjectMap<IEntity> result = new IntObjectHashMap<>();
        Map<String, IEntity> map = null;

        INDEX_IDS.clear();

        if (controller instanceof BaseFilmController)
        {
            BaseFilmController base = (BaseFilmController) controller;

            map = base.getEntities();

            if (map != null && base.film != null)
            {
                List<Replay> replays = base.film.replays.getList();

                for (int i = 0; i < replays.size(); i++)
                {
                    IEntity entity = map.get(replays.get(i).getId());

                    if (entity != null)
                    {
                        result.put(i, entity);
                        INDEX_IDS.put(i, replays.get(i).getId());
                    }
                }

                return result;
            }
        }
        else if (controller != null)
        {
            try
            {
                Method method = controller.getClass().getMethod("getEntities");
                Object value = method.invoke(controller);

                if (value instanceof Map)
                {
                    map = (Map<String, IEntity>) value;
                }
            }
            catch (ReflectiveOperationException | RuntimeException e)
            {}
        }

        if (map != null)
        {
            int i = 0;

            for (Map.Entry<String, IEntity> entry : map.entrySet())
            {
                if (entry.getValue() != null)
                {
                    result.put(i, entry.getValue());
                    INDEX_IDS.put(i, entry.getKey());
                }

                i++;
            }
        }

        return result;
    }

    /**
     * The replay index an anchor points at, {@code -1} for none. The addon only ever tests it for {@code >= 0}
     * or compares it with another entity's index, so a found target gives its real index and an anchor whose
     * target is not among the current entities still counts as anchored (0).
     */
    public static int anchorReplay(Anchor anchor)
    {
        if (anchor == null || !anchor.hasTarget())
        {
            return -1;
        }

        Map<String, IEntity> entities = FilmControllerContext.instance.entities;

        if (entities != null && anchor.replay != null)
        {
            int i = 0;

            for (String id : entities.keySet())
            {
                if (id.equals(anchor.replay))
                {
                    return i;
                }

                i++;
            }
        }

        return 0;
    }

    public static int guiScale()
    {
        return Math.max(1, Math.round(BBSModClient.getGUIScale()));
    }

    public static KeyframeChannel channel(ReplayKeyframes keyframes, String id)
    {
        BaseValue value = keyframes.get(id);

        return value instanceof KeyframeChannel ? (KeyframeChannel) value : null;
    }
}
