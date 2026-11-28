package mchorse.bbs_mod.events;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Compatibility bus for addons written against the BBS 2.x {@code events} package.
 *
 * <p>It is the same bus as {@link mchorse.bbs_mod.api.EventBus} (so native
 * {@code mchorse.bbs_mod.api.Subscribe} handlers keep working), and additionally collects
 * methods annotated with {@link Subscribe}. Native events posted by BBS FS are translated into
 * their 2.x counterparts from {@code events.register} before they reach those handlers, see
 * {@link LegacyEvents}.</p>
 */
public class EventBus extends mchorse.bbs_mod.api.EventBus
{
    private static final Logger LOGGER = LogManager.getLogger("BBS API");

    private final Map<Class<?>, CopyOnWriteArrayList<Subscription>> legacy = new HashMap<>();

    @Override
    public void register(Object subscriber)
    {
        super.register(subscriber);

        Set<String> visited = new HashSet<>();

        for (Class<?> clazz = subscriber.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass())
        {
            for (Method method : clazz.getDeclaredMethods())
            {
                if (visited.add(signature(method)) && method.isAnnotationPresent(Subscribe.class) && method.getParameterCount() == 1)
                {
                    synchronized (this.legacy)
                    {
                        this.legacy
                            .computeIfAbsent(method.getParameterTypes()[0], (type) -> new CopyOnWriteArrayList<>())
                            .add(new Subscription(subscriber, method));
                    }
                }
            }
        }
    }

    @Override
    public void post(Object event)
    {
        super.post(event);

        Object translated = LegacyEvents.translate(event);

        if (translated != null)
        {
            this.dispatch(translated);
        }
        else if (event.getClass().getName().startsWith("mchorse.bbs_mod.events."))
        {
            this.dispatch(event);
        }
    }

    private void dispatch(Object event)
    {
        for (Class<?> clazz = event.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass())
        {
            CopyOnWriteArrayList<Subscription> list;

            synchronized (this.legacy)
            {
                list = this.legacy.get(clazz);
            }

            if (list == null)
            {
                continue;
            }

            for (Subscription subscription : list)
            {
                try
                {
                    subscription.method.invoke(subscription.target, event);
                }
                catch (Throwable e)
                {
                    Throwable cause = e instanceof InvocationTargetException && e.getCause() != null ? e.getCause() : e;

                    LOGGER.error("Subscriber {}.{}() failed to handle {}!",
                        subscription.target.getClass().getName(),
                        subscription.method.getName(),
                        event.getClass().getSimpleName(),
                        cause);
                }
            }
        }
    }

    private static String signature(Method method)
    {
        StringBuilder builder = new StringBuilder(method.getName());

        for (Class<?> type : method.getParameterTypes())
        {
            builder.append(':').append(type.getName());
        }

        return builder.toString();
    }
}
