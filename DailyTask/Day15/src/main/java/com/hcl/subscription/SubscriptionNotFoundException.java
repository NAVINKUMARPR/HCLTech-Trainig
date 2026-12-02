package com.hcl.subscription;

/**
 * Custom exception thrown when a requested subscription cannot be found.
 */
public class SubscriptionNotFoundException extends RuntimeException {

    public SubscriptionNotFoundException(String subscriptionId) {
        super("Subscription not found for ID: " + subscriptionId);
    }
}
