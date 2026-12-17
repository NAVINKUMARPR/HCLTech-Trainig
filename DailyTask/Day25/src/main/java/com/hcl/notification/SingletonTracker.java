package com.hcl.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Default singleton-scoped bean: one shared instance per Spring container.
 */
@Component
public class SingletonTracker {

    public SingletonTracker() {
        System.out.println("[Lifecycle] SingletonTracker: constructor (identityHash="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] SingletonTracker: @PostConstruct init()");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[Lifecycle] SingletonTracker: @PreDestroy destroy()");
    }
}
