package mchorse.bbs_mod.events;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * BBS 2.x style subscriber marker, kept so addons built against the {@code events} package
 * (like IRLights) load unchanged. See {@link EventBus}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Subscribe
{}
