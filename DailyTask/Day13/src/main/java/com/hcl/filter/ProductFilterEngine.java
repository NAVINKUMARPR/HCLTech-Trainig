package com.hcl.filter;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Core Product Filter Engine built with Predicate, Function, Consumer, and Supplier.
 */
public class ProductFilterEngine {

    /**
     * Filters products matching the given Predicate.
     */
    public List<Product> filter(List<Product> products, Predicate<Product> predicate) {
        return products.stream()
                .filter(predicate)
                .toList();
    }

    /**
     * Transforms products using a Function (or chained Functions).
     */
    public <R> List<R> transform(List<Product> products, Function<Product, R> mapper) {
        return products.stream()
                .map(mapper)
                .toList();
    }

    /**
     * Consumes/prints each item using the provided Consumer.
     */
    public <T> void processAll(List<T> items, Consumer<T> consumer) {
        items.forEach(consumer);
    }

    /**
     * Returns the first matching product, or creates a default using Supplier if none match.
     */
    public Product findFirstOrDefault(List<Product> products,
                                      Predicate<Product> predicate,
                                      Supplier<Product> defaultSupplier) {
        return products.stream()
                .filter(predicate)
                .findFirst()
                .orElseGet(defaultSupplier);
    }
}
