package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseKeyframeFactoryValue;
import mchorse.bbs_mod.ui.forms.editors.IFormFieldBinding;
import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UIColor;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.pose.Transform;
import mchorse.bbs_mod.ui.utils.BoneSelection;
import mchorse.bbs_mod.ui.utils.IBoneSelectionHost;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.utils.UISplitter;
import mchorse.bbs_mod.ui.utils.UIConstants;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.bones.UIBonePicker;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class UIFormPanel <T extends Form> extends UIElement
{
    private static final float DEFAULT_OPTIONS_WIDTH = 0.1F;

    /**
     * Fold state per section id, for the session. Panels are rebuilt from
     * scratch whenever the editor is (a viewport bone click alone does it), so
     * a section built at its default every time would keep re-folding under the
     * user; this remembers what they last left open.
     */
    private static final Map<String, Boolean> sectionFolds = new HashMap<>();

    protected UIForm editor;
    protected T form;

    public UIScrollView options;
    public UISplitter draggable;

    public UIFormPanel(UIForm editor)
    {
        this.editor = editor;

        /* Match the tree's default share; keep earlier fractional and pixel settings separate. */
        this.draggable = UISplitter.fraction("form_panel_fraction." + this.getClass().getSimpleName(), DEFAULT_OPTIONS_WIDTH, 0F, 0.5F);
        this.draggable.measure(this, this::getParent).fromEnd().onChange(() ->
        {
            this.options.w(this.draggable.getValue()).resize();
            this.draggable.resize();
        });

        this.options = UI.scrollView(UIConstants.MARGIN, UIConstants.SCROLL_PADDING);
        this.options.scroll.cancelScrolling();
        /* Measure the share against the full editor, like the tree, reserving the tab strip on the right. */
        this.options.relative(this.editor).x(1F, -20).w(this.draggable.getValue()).minW(140).h(1F).anchorX(1F);

        this.draggable.relative(this.options).x(0F).y(0.5F).w(6).h(40).anchor(0.5F, 0.5F);

        this.add(this.options, this.draggable);
    }

    /**
     * A collapsible section whose fold state outlives panel rebuilds: it opens
     * as the user last left it ({@code defaultExpanded} only on first sight),
     * keyed by {@code id} across the session.
     */
    protected UISection section(IKey title, String id, boolean defaultExpanded)
    {
        return new UISection(title).remember(sectionFolds, id, defaultExpanded);
    }

    public void startEdit(T form)
    {
        this.form = form;
    }

    public void finishEdit()
    {}

    public void pickBone(String bone)
    {}

    /**
     * Try to select the given bone within this panel's own bone list. Panels that present a
     * list of bones (IK, physics, constraints) override this to keep themselves active when a
     * body part is picked in the viewport, instead of bouncing the user back to the pose editor.
     *
     * @return true if the bone was found in the list and selected.
     */
    public boolean pickBoneInList(String bone)
    {
        return false;
    }

    private final BoneSelection detachedSelection = new BoneSelection();

    /**
     * The bone the animator is working on, owned by the editor this panel is shown in. Resolved
     * through the widget tree on every use: these panels are rebuilt whenever a body part is
     * clicked, so nothing they hold themselves survives.
     *
     * <p>A panel's own {@code selectedBone} field is what it currently displays, derived from
     * this and written back into it — not a second source of truth.</p>
     */
    protected BoneSelection boneSelection()
    {
        IBoneSelectionHost host = this.getAncestor(IBoneSelectionHost.class);

        return host == null ? this.detachedSelection : host.getBoneSelection();
    }

    /**
     * Eyedropper backend for this panel's {@link UIBonePicker}s: arms the form editor's
     * viewport stencil pick and accepts only bones of the form this panel edits — a
     * click on another body part (or a miss) reports null, i.e. cancels.
     */
    protected UIBonePicker.Viewport viewportBonePicking()
    {
        return new UIBonePicker.Viewport()
        {
            @Override
            public void startPicking(Consumer<String> callback)
            {
                UIFormEditor formEditor = UIFormPanel.this.getParent(UIFormEditor.class);

                if (formEditor == null)
                {
                    callback.accept(null);

                    return;
                }

                formEditor.startBonePicking((pair) -> callback.accept(pair != null && pair.a == UIFormPanel.this.form ? pair.b : null));
            }

            @Override
            public void stopPicking()
            {
                UIFormEditor formEditor = UIFormPanel.this.getParent(UIFormEditor.class);

                if (formEditor != null)
                {
                    formEditor.stopBonePicking();
                }
            }
        };
    }

    /* BBS 2.x editor panel API.
     *
     * In BBS 2.x the form panels know how to bind their fields to film keyframes. BBS FS edits a replay's
     * keyframes in the replay editor instead, so here a field simply edits the form value: these keep the 2.x
     * signatures (compiled addons call them) and do the plain thing. */

    /** Where edits go while a film is being edited; none means edit the form value directly. */
    protected IFormFieldBinding getFieldBinding()
    {
        return null;
    }

    /** Whether the value is driven by a keyframe track, which in BBS FS the form panels never are. */
    protected boolean isAnimated(BaseKeyframeFactoryValue<?> value)
    {
        return false;
    }

    protected <V> V getValue(BaseKeyframeFactoryValue<V> value)
    {
        return value.get();
    }

    protected <V> void setValue(BaseKeyframeFactoryValue<V> value, V newValue)
    {
        IFormFieldBinding binding = this.getFieldBinding();

        if (binding != null)
        {
            binding.set(value, newValue);
        }
        else
        {
            value.set(newValue);
        }
    }

    protected <V> void editValue(BaseKeyframeFactoryValue<V> value, Consumer<V> edit)
    {
        V current = value.get();

        edit.accept(current);
        this.setValue(value, current);
    }

    /*
     * animate() in BBS 2.x is what puts the property's value into the field and keeps it there: every frame the
     * field is not being worked in, it shows what the property holds now. That is what makes a value changed
     * from elsewhere (a gizmo in the viewport, a reopened panel) show up in the panel. BBS FS has the same
     * mechanism on any element, UIElement.valueBinding, so the 2.x calls are mapped onto it.
     */

    protected UITrackpad animate(UITrackpad element, Supplier<? extends BaseKeyframeFactoryValue<? extends Number>> property)
    {
        return this.sync(element, property);
    }

    protected UIToggle animate(UIToggle element, Supplier<? extends BaseKeyframeFactoryValue<Boolean>> property)
    {
        return this.sync(element, property);
    }

    protected UITextbox animate(UITextbox element, Supplier<? extends BaseKeyframeFactoryValue<String>> property)
    {
        return this.sync(element, property);
    }

    protected UIColor animate(UIColor element, Supplier<? extends BaseKeyframeFactoryValue<Color>> property)
    {
        return this.sync(element, property);
    }

    protected UIPropTransform animate(UIPropTransform element, Supplier<? extends BaseKeyframeFactoryValue<Transform>> property)
    {
        return this.bindValue(element, () ->
        {
            BaseKeyframeFactoryValue<Transform> value = property.get();

            if (value != null && value.get() != null)
            {
                element.setTransform(value.get());
            }
        });
    }

    protected <V, E extends UIElement> E animate(E element, Supplier<? extends BaseKeyframeFactoryValue<? extends V>> property, Supplier<Boolean> isEditing, Consumer<? super V> apply)
    {
        return this.sync(element, property, isEditing, apply);
    }

    protected UITrackpad sync(UITrackpad element, Supplier<? extends BaseKeyframeFactoryValue<? extends Number>> property)
    {
        return this.bindValue(element, () ->
        {
            BaseKeyframeFactoryValue<? extends Number> value = property.get();

            if (value != null && value.get() != null)
            {
                element.setValue(value.get().doubleValue());
            }
        });
    }

    protected UIToggle sync(UIToggle element, Supplier<? extends BaseKeyframeFactoryValue<Boolean>> property)
    {
        return this.bindValue(element, () ->
        {
            BaseKeyframeFactoryValue<Boolean> value = property.get();

            if (value != null && value.get() != null)
            {
                element.setValue(value.get());
            }
        });
    }

    protected UITextbox sync(UITextbox element, Supplier<? extends BaseKeyframeFactoryValue<String>> property)
    {
        return this.bindValue(element, () ->
        {
            BaseKeyframeFactoryValue<String> value = property.get();

            if (value != null)
            {
                element.setText(value.get());
            }
        });
    }

    protected UIColor sync(UIColor element, Supplier<? extends BaseKeyframeFactoryValue<Color>> property)
    {
        return this.bindValue(element, () ->
        {
            BaseKeyframeFactoryValue<Color> value = property.get();

            if (value != null && value.get() != null)
            {
                element.setColor(value.get().getARGBColor());
            }
        });
    }

    protected <V, E extends UIElement> E sync(E element, Supplier<? extends BaseKeyframeFactoryValue<? extends V>> property, Supplier<Boolean> isEditing, Consumer<? super V> apply)
    {
        return this.bindValue(element, () ->
        {
            BaseKeyframeFactoryValue<? extends V> value = property.get();

            if (value != null && (isEditing == null || !isEditing.get()))
            {
                apply.accept(value.get());
            }
        });
    }

    /** Fills the element now and then every frame it is not being edited. */
    private <E extends UIElement> E bindValue(E element, Runnable fill)
    {
        element.valueBinding(fill);
        fill.run();

        return element;
    }

    protected <E extends UIElement> E decorateAnimatable(E element, Supplier<? extends BaseKeyframeFactoryValue<?>> property)
    {
        return element;
    }
}
