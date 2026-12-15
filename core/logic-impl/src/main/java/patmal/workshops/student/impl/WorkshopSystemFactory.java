package patmal.workshops.student.impl;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.config.WorkshopSystemConfig;

/**
 * The bridge: hands out a Spring-built WorkshopSystem to code that knows nothing about Spring
 * (for example the tester).
 *
 * Every call starts a NEW container, so every call returns a new, empty and independent
 * system with its own repository. Nothing is kept in a static field.
 */
public final class WorkshopSystemFactory {

    private WorkshopSystemFactory() {
        // only the static method is used
    }

    public static WorkshopSystem create() {
        // The container is not closed here: the system it returns keeps working while the
        // caller uses it, and the caller gets only the WorkshopSystem, without Spring types.
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(WorkshopSystemConfig.class);
        return context.getBean(WorkshopSystem.class);
    }
}