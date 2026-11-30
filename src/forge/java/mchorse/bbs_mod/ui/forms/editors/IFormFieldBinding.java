package mchorse.bbs_mod.ui.forms.editors;

import mchorse.bbs_mod.settings.values.base.BaseKeyframeFactoryValue;

/** BBS 2.x binding between a form editor field and the place its value is stored (film keyframes). */
public interface IFormFieldBinding
{
    <V> void set(BaseKeyframeFactoryValue<V> value, V newValue);
}
