package mchorse.bbs_mod.forms;

import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;

import java.util.ArrayList;
import java.util.List;

/** BBS 2.x per-form-category visibility toggles. In memory only. */
public class VisibilityManager
{
    private final List<ValueBoolean> visibility = new ArrayList<>();

    public ValueBoolean get(String id)
    {
        return this.get(id, true);
    }

    public ValueBoolean get(String id, boolean defaultValue)
    {
        for (ValueBoolean value : this.visibility)
        {
            if (value.getId().equals(id))
            {
                return value;
            }
        }

        ValueBoolean value = new ValueBoolean(id, defaultValue);

        this.visibility.add(value);

        return value;
    }

    public void remove(String id)
    {
        this.visibility.removeIf((value) -> value.getId().equals(id));
    }

    public void read()
    {}

    public void write()
    {}
}
