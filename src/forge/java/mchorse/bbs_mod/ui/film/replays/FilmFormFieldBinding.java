package mchorse.bbs_mod.ui.film.replays;

import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.settings.values.base.BaseKeyframeFactoryValue;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.forms.editors.IFormFieldBinding;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

/**
 * BBS 2.x binding of form editor fields to film keyframes. With auto keyframe on, an edit of a form property becomes
 * a keyframe on the replay's track for that property at the film cursor (the same track the replay editor shows);
 * otherwise the value is written to the form itself. Both paths change values the film's undo handler watches, so
 * they land in the undo history like any other edit.
 */
public class FilmFormFieldBinding implements IFormFieldBinding
{
    private final UIFilmPanel filmPanel;

    public FilmFormFieldBinding(UIFilmPanel filmPanel)
    {
        this.filmPanel = filmPanel;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <V> void set(BaseKeyframeFactoryValue<V> value, V newValue)
    {
        if (this.filmPanel != null && this.filmPanel.isAutoKey() && this.filmPanel.replayEditor != null)
        {
            Replay replay = this.filmPanel.replayEditor.getReplay();
            KeyframeChannel channel = replay == null ? null : this.channel(replay, value);

            if (channel != null)
            {
                channel.insert(this.filmPanel.getCursor(), newValue);

                return;
            }
        }

        value.set(newValue);
    }

    private KeyframeChannel channel(Replay replay, BaseKeyframeFactoryValue<?> value)
    {
        TrackId track = TrackId.parse(FormUtils.getPropertyPath(value));

        if (track == null)
        {
            return null;
        }

        KeyframeChannel channel = replay.properties.get(track);

        return channel != null ? channel : replay.properties.create(value);
    }
}
