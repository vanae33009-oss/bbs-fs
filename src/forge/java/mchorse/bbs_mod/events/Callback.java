package mchorse.bbs_mod.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Simple multi-listener callback holder (BBS 2.x API). */
public class Callback<T>
{
    private final List<T> listeners = new ArrayList<>();
    private final T invoker;

    public Callback(Function<List<T>, T> invokerFactory)
    {
        this.invoker = invokerFactory.apply(this.listeners);
    }

    public void register(T listener)
    {
        this.listeners.add(listener);
    }

    public T invoker()
    {
        return this.invoker;
    }
}
