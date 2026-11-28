package mchorse.bbs_mod.events;

import mchorse.bbs_mod.events.register.RegisterSettingsEvent;
import mchorse.bbs_mod.events.register.RegisterSourcePacksEvent;

/**
 * Translates the native BBS FS events into the BBS 2.x events from {@code events.register}.
 * Client events are only touched by name first, so a dedicated server never loads their classes.
 */
final class LegacyEvents
{
    private static final String CLIENT_PREFIX = "mchorse.bbs_mod.api.client.events.";

    private LegacyEvents()
    {}

    static Object translate(Object event)
    {
        if (event instanceof mchorse.bbs_mod.api.events.RegisterSourcePacksEvent)
        {
            return new RegisterSourcePacksEvent(((mchorse.bbs_mod.api.events.RegisterSourcePacksEvent) event).provider);
        }

        if (event instanceof mchorse.bbs_mod.api.events.RegisterSettingsEvent)
        {
            return new RegisterSettingsEvent();
        }

        if (event.getClass().getName().startsWith(CLIENT_PREFIX))
        {
            return LegacyClientEvents.translate(event);
        }

        return null;
    }
}
