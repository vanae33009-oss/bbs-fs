package mchorse.bbs_mod.ui.film.replays;

import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;

/**
 * BBS 2.x name of the film panel's form editor host. BBS FS edits a replay's forms through the replay editor's body
 * part selection instead, so this is a view of that selection: {@link #editor} is a stand-in panel whose
 * {@code form} is the form the replay editor currently works on, which is all addons read from it.
 */
public class UIFilmFormEditor
{
    public UIForm editor;

    private static final UIFilmFormEditor INSTANCE = new UIFilmFormEditor();

    private UIFilmFormEditor()
    {}

    /** The form the replay editor works on now, or null when there is no replay or form. */
    public static UIFilmFormEditor of(UIReplaysEditor replays)
    {
        Form form = selectedForm(replays);

        if (form == null)
        {
            INSTANCE.editor = null;

            return null;
        }

        if (INSTANCE.editor == null)
        {
            INSTANCE.editor = new Stand();
        }

        INSTANCE.editor.form = form;

        return INSTANCE;
    }

    @SuppressWarnings("unchecked")
    private static Form selectedForm(UIReplaysEditor replays)
    {
        if (replays == null)
        {
            return null;
        }

        Replay replay = replays.getReplay();

        if (replay == null || replay.form.get() == null)
        {
            return null;
        }

        String path = replays.getSelectedPartPath();
        Form root = replay.form.get();

        if (path == null || path.isEmpty())
        {
            return root;
        }

        Form form = FormUtils.getForm(root, path);

        return form == null ? root : form;
    }

    /** A form panel with nothing on it. */
    private static class Stand extends UIForm<Form>
    {}
}
