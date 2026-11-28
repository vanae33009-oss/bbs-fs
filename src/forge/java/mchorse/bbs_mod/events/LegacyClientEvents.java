package mchorse.bbs_mod.events;

import mchorse.bbs_mod.events.register.RegisterClientSettingsEvent;
import mchorse.bbs_mod.events.register.RegisterDashboardPanelsEvent;
import mchorse.bbs_mod.events.register.RegisterL10nEvent;

/** Client half of {@link LegacyEvents}; never loaded on a dedicated server. */
final class LegacyClientEvents
{
    private LegacyClientEvents()
    {}

    static Object translate(Object event)
    {
        if (event instanceof mchorse.bbs_mod.api.client.events.RegisterClientSettingsEvent)
        {
            return new RegisterClientSettingsEvent();
        }

        if (event instanceof mchorse.bbs_mod.api.client.events.RegisterL10nEvent)
        {
            return new RegisterL10nEvent(((mchorse.bbs_mod.api.client.events.RegisterL10nEvent) event).l10n);
        }

        if (event instanceof mchorse.bbs_mod.api.client.events.L10nReloadEvent)
        {
            return new L10nReloadEvent(((mchorse.bbs_mod.api.client.events.L10nReloadEvent) event).l10n);
        }

        if (event instanceof mchorse.bbs_mod.api.client.events.RegisterDashboardPanelsEvent)
        {
            return new RegisterDashboardPanelsEvent(((mchorse.bbs_mod.api.client.events.RegisterDashboardPanelsEvent) event).dashboard);
        }

        return null;
    }
}
