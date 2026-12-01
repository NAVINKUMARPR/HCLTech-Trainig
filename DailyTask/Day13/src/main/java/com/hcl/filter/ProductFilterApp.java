package com.hcl.filter;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Day 13 Runner: demonstrates Predicate composition, Function chaining,
 * Consumer printing, Supplier defaults, and method references everywhere possible.
 */
public class ProductFilterApp {

    public static void main(String[] args) {
        ProductFilterEngine engine = new ProductFilterEngine();

        List<Product> catalog = List.of(
                new Product("Wireless Mouse", "Electronics", 29.99, true),
                new Product("Mechanical Keyboard", "Electronics", 89.99, true),
                new Product("4K Monitor", "Electronics", 399.99, false),
                new Product("Standing Desk", "Furniture", 249.99, true),
                new Product("Coffee Mug", "Kitchen", 14.99, true),
                new Product("Espresso Machine", "Kitchen", 499.99, false)
        );

        // 1. Predicate composition (price, category, in-stock)
        // Rewritten lambda (p -> p.isInStock()) -> method reference (Product::isInStock)
        Predicate<Product> isInStock = Product::isInStock;
        Predicate<Product> isUnder100 = p -> p.getPrice() <= 100.0;
        Predicate<Product> isElectronics = p -> "Electronics".equalsIgnoreCase(p.getCategory());
        Predicate<Product> isKitchen = p -> "Kitchen".equalsIgnoreCase(p.getCategory());

        Predicate<Product> affordableInStockElectronics = isInStock.and(isElectronics).and(isUnder100);
        Predicate<Product> electronicsOrKitchenInStock = isInStock.and(isElectronics.or(isKitchen));
        Predicate<Product> outOfStock = isInStock.negate();

        // 2. Function chains (andThen / compose) using method references
        Function<Product, Product> applyDiscount = Product::withTenPercentDiscount;
        Function<Product, String> toSummary = Product::toSummary;
        Function<String, String> toUpper = String::toUpperCase;
        Function<String, String> addTag = ProductFilterApp::addDealTag;

        // Chain: Product -> discounted Product -> summary -> UPPERCASE -> "[DEAL] ..."
        Function<Product, String> dealPipeline = applyDiscount
                .andThen(toSummary)
                .andThen(toUpper)
                .andThen(addTag);

        // 3. Consumer using method reference (System.out::println)
        Consumer<String> printLine = System.out::println;
        Consumer<Product> printProduct = System.out::println;

        // 4. Supplier using constructor reference (Product::new) and static helper
        Supplier<Product> emptyFallback = Product::new;
        Supplier<List<Product>> sampleFallbackList = ProductFilterApp::defaultCatalog;

        System.out.println("=== 1. Affordable In-Stock Electronics (10% Off Pipeline) ===");
        List<Product> filteredDeals = engine.filter(catalog, affordableInStockElectronics);
        List<String> formattedDeals = engine.transform(filteredDeals, dealPipeline);
        engine.processAll(formattedDeals, printLine);

        System.out.println("\n=== 2. In-Stock Electronics OR Kitchen ===");
        List<Product> mixed = engine.filter(catalog, electronicsOrKitchenInStock);
        engine.processAll(mixed, printProduct);

        System.out.println("\n=== 3. Out-of-Stock Products (Predicate.negate) ===");
        List<Product> unavailable = engine.filter(catalog, outOfStock);
        engine.processAll(unavailable, printProduct);

        System.out.println("\n=== 4. Supplier Default When Filter Matches Nothing ===");
        Predicate<Product> luxuryInStock = isInStock.and(p -> p.getPrice() > 1000.0);
        Product foundOrDefault = engine.findFirstOrDefault(catalog, luxuryInStock, emptyFallback);
        printProduct.accept(foundOrDefault);

        System.out.println("\n=== 5. Backup Catalog From Supplier ===");
        engine.processAll(sampleFallbackList.get(), printProduct);
    }

    private static String addDealTag(String text) {
        return "[DEAL] " + text;
    }

    private static List<Product> defaultCatalog() {
        return List.of(new Product("Starter Notebook", "Stationery", 5.00, true));
    }
}
