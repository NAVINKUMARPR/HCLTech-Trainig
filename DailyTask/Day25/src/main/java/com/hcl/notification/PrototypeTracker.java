package com.hcl.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Prototype-scoped bean: a fresh instance is created on every getBean() request.
 * Note: Spring invokes @PostConstruct on creation, but does NOT manage @PreDestroy for prototype beans.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeTracker {

    public PrototypeTracker() {
        System.out.println("[Lifecycle] PrototypeTracker: constructor (identityHash="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] PrototypeTracker: @PostConstruct init() for identityHash="
                + System.identityHashCode(this));
    }

    @PreDestroy
    public void destroy() {
        // Spring does not call @PreDestroy for prototype-scoped beans.
        System.out.println("[Lifecycle] PrototypeTracker: @PreDestroy destroy()");
    }
}
