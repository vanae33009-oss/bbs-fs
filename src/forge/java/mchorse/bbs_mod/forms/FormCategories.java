package mchorse.bbs_mod.forms;

import mchorse.bbs_mod.forms.categories.FormCategory;
import mchorse.bbs_mod.forms.sections.ExtraFormSection;
import mchorse.bbs_mod.forms.sections.FormSection;
import mchorse.bbs_mod.forms.sections.ModelFormSection;
import mchorse.bbs_mod.forms.sections.RecentFormSection;
import mchorse.bbs_mod.forms.sections.UserFormSection;
import mchorse.bbs_mod.utils.watchdog.IWatchDogListener;
import mchorse.bbs_mod.utils.watchdog.WatchDogEvent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class FormCategories implements IWatchDogListener
{
    /**
     * Sections an addon added to the palette.
     *
     * <p>Factories rather than sections, because {@link #setup()} runs again on every asset
     * reload and rebuilds its list from scratch — a section handed over once would be thrown
     * away the first time the user touched a file.</p>
     */
    private static final List<Function<FormCategories, FormSection>> EXTRA_SECTIONS = new ArrayList<>();

    public final CategoryPreferences preferences = new CategoryPreferences();

    /** BBS 2.x API: per-category visibility toggles. */
    public final VisibilityManager visibility = new VisibilityManager();

    private List<FormSection> sections = new ArrayList<>();
    private RecentFormSection recentForms = new RecentFormSection(this);
    private UserFormSection userForms = new UserFormSection(this);

    private long lastUpdate;

    /** Sections built by {@link #EXTRA_SECTIONS} factories in the last rebuild. */
    private final List<FormSection> factorySections = new ArrayList<>();

    private boolean isOwnSection(FormSection section)
    {
        return section == this.recentForms
            || section == this.userForms
            || section instanceof ModelFormSection
            || section instanceof mchorse.bbs_mod.forms.sections.ParticleFormSection
            || section instanceof ExtraFormSection
            || this.factorySections.contains(section);
    }

    /**
     * Adds a section — a top-level tab — to the form palette.
     *
     * <p>Without this, an addon's forms worked but had nowhere to be picked from: the list of
     * sections was private and built from scratch in {@link #setup()}.</p>
     */
    public static void registerSection(Function<FormCategories, FormSection> factory)
    {
        EXTRA_SECTIONS.add(factory);
    }

    /* Setup */

    public void setup()
    {
        this.setup(true);
    }

    /** Rebuild asset sections without re-reading user categories whose saves may still be queued. */
    public void reloadAssets()
    {
        this.setup(false);
    }

    private void setup(boolean reloadUserForms)
    {
        /* BBS 2.x addons put their section straight into the list (IRLights does it by reflection, once, at
         * startup). The list is rebuilt from scratch below, so whatever it holds that is neither one of the
         * standard sections nor made by a registered factory is an addon's own and must survive the rebuild. */
        List<FormSection> foreign = new ArrayList<>();

        for (FormSection section : this.sections)
        {
            if (!this.isOwnSection(section))
            {
                foreign.add(section);
            }
        }

        this.factorySections.clear();
        this.sections.clear();
        this.sections.add(this.recentForms);
        this.sections.add(this.userForms);
        this.sections.add(new ModelFormSection(this));
        this.sections.add(new mchorse.bbs_mod.forms.sections.ParticleFormSection(this));
        this.sections.add(new ExtraFormSection(this));

        for (Function<FormCategories, FormSection> factory : EXTRA_SECTIONS)
        {
            FormSection made = factory.apply(this);

            this.factorySections.add(made);
            this.sections.add(made);
        }

        this.sections.addAll(foreign);

        for (FormSection section : this.sections)
        {
            if (reloadUserForms || (section != this.recentForms && section != this.userForms))
            {
                section.initiate();
            }
        }

        this.markDirty();
        this.preferences.read();
    }

    public long getLastUpdate()
    {
        return lastUpdate;
    }

    public void markDirty()
    {
        this.lastUpdate = System.currentTimeMillis();
    }

    public RecentFormSection getRecentForms()
    {
        return this.recentForms;
    }

    public UserFormSection getUserForms()
    {
        return this.userForms;
    }

    public List<FormCategory> getAllCategories()
    {
        return this.getAllCategories(true, true);
    }

    public List<FormCategory> getAllCategories(boolean includeModels, boolean includeParticles)
    {
        List<FormCategory> formCategories = new ArrayList<>();

        for (FormSection section : this.sections)
        {
            if ((!includeModels && section instanceof ModelFormSection)
                || (!includeParticles && section instanceof mchorse.bbs_mod.forms.sections.ParticleFormSection))
            {
                continue;
            }

            formCategories.addAll(section.getCategories());
        }

        return formCategories;
    }

    @Override
    public void accept(Path path, WatchDogEvent event)
    {
        for (FormSection section : this.sections)
        {
            section.accept(path, event);
        }
    }
}
