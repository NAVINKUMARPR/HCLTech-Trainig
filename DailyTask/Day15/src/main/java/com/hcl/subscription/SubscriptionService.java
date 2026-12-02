package com.hcl.subscription;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Lookup service refactored from null-returning methods to Optional and orElseThrow.
 */
public class SubscriptionService {

    private final Map<String, Subscription> store = new HashMap<>();

    /** Adds or updates a subscription in the in-memory store. */
    public void save(Subscription subscription) {
        if (subscription != null && subscription.id() != null) {
            store.put(subscription.id(), subscription);
        }
    }

    /**
     * Null-safe lookup returning Optional instead of null.
     * Avoids cascading null checks in callers.
     */
    public Optional<Subscription> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Retrieves a subscription or throws SubscriptionNotFoundException via orElseThrow.
     */
    public Subscription getByIdOrThrow(String id) {
        return findById(id)
                .orElseThrow(() -> new SubscriptionNotFoundException(id));
    }

    /**
     * Looks up a customer's plan name safely using Optional transformations.
     */
    public String getPlanNameOrDefault(String id, String fallbackPlan) {
        return findById(id)
                .map(Subscription::planName)
                .orElse(fallbackPlan);
    }
}
