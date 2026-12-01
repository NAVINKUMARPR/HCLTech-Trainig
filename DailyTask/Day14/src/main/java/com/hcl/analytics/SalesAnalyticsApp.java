package com.hcl.analytics;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Day 14: Sales Analytics over 1,000 orders using Java Streams & Collectors,
 * plus sequential vs parallel stream timing on a CPU-heavy map.
 */
public class SalesAnalyticsApp {

    private static final int ORDER_COUNT = 1_000;

    public static void main(String[] args) {
        List<Order> orders = generateOrders(ORDER_COUNT);

        // 1. Revenue by category (groupingBy + summingDouble)
        Map<String, Double> revenueByCategory = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::category,
                        Collectors.summingDouble(Order::totalAmount)
                ));

        System.out.println("=== 1. Revenue by Category ===");
        revenueByCategory.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .forEach(entry -> System.out.printf("%-12s : $%,.2f%n", entry.getKey(), entry.getValue()));

        // 2. Top 3 customers by total spend
        List<Map.Entry<String, Double>> top3Customers = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customer,
                        Collectors.summingDouble(Order::totalAmount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .toList();

        System.out.println("\n=== 2. Top 3 Customers ===");
        for (int i = 0; i < top3Customers.size(); i++) {
            Map.Entry<String, Double> entry = top3Customers.get(i);
            System.out.printf("#%d %-10s : $%,.2f%n", i + 1, entry.getKey(), entry.getValue());
        }

        // 3. Orders partitioned by status (COMPLETED vs PENDING)
        Map<Boolean, List<Order>> partitionedByStatus = orders.stream()
                .collect(Collectors.partitioningBy(Order::isCompleted));

        System.out.println("\n=== 3. Orders Partitioned by Status ===");
        System.out.println("Completed (true) : " + partitionedByStatus.get(true).size() + " orders");
        System.out.println("Pending   (false): " + partitionedByStatus.get(false).size() + " orders");

        // 4. Average basket size (average items per order & average order value)
        double avgItemsPerOrder = orders.stream()
                .collect(Collectors.averagingInt(Order::quantity));
        double avgOrderValue = orders.stream()
                .collect(Collectors.averagingDouble(Order::totalAmount));

        System.out.println("\n=== 4. Average Basket Size ===");
        System.out.printf("Average items per order : %.2f items%n", avgItemsPerOrder);
        System.out.printf("Average order value     : $%,.2f%n", avgOrderValue);

        // 5. Comma-joined distinct product list
        String joinedProducts = orders.stream()
                .map(Order::product)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println("\n=== 5. Comma-Joined Product List ===");
        System.out.println(joinedProducts);

        // 6. Sequential vs Parallel timing for a CPU-heavy map
        System.out.println("\n=== 6. Sequential vs Parallel (CPU-Heavy Map) ===");

        long seqStart = System.nanoTime();
        double seqTotal = orders.stream()
                .mapToDouble(SalesAnalyticsApp::heavyRiskScore)
                .sum();
        long seqTimeMs = (System.nanoTime() - seqStart) / 1_000_000;

        long parStart = System.nanoTime();
        double parTotal = orders.parallelStream()
                .mapToDouble(SalesAnalyticsApp::heavyRiskScore)
                .sum();
        long parTimeMs = (System.nanoTime() - parStart) / 1_000_000;

        System.out.printf("Sequential : %d ms (score sum = %.2f)%n", seqTimeMs, seqTotal);
        System.out.printf("Parallel   : %d ms (score sum = %.2f)%n", parTimeMs, parTotal);
    }

    /**
     * Simulates a CPU-intensive calculation per order so sequential vs parallel timing is visible.
     */
    private static double heavyRiskScore(Order order) {
        double score = order.totalAmount();
        for (int i = 1; i <= 25_000; i++) {
            score = Math.sin(score + i) * 0.5 + Math.sqrt(Math.abs(score) + i);
        }
        return score;
    }

    /**
     * Generates deterministic sample orders for reproducible analytics.
     */
    private static List<Order> generateOrders(int count) {
        Random random = new Random(42);
        String[] customers = {"Alice", "Bob", "Charlie", "Diana", "Ethan", "Fiona", "George", "Hannah"};
        String[] categories = {"Electronics", "Books", "Clothing", "Home", "Sports"};
        String[][] productsByCategory = {
                {"Laptop", "Wireless Mouse", "Mechanical Keyboard"},
                {"Java Guide", "Clean Code", "Algorithms"},
                {"Jacket", "Running Shoes", "T-Shirt"},
                {"Coffee Maker", "Desk Lamp", "Blender"},
                {"Yoga Mat", "Dumbbell Set", "Tennis Racket"}
        };
        double[][] pricesByCategory = {
                {899.99, 29.99, 89.99},
                {39.99, 44.99, 59.99},
                {79.99, 119.99, 24.99},
                {99.99, 34.99, 64.99},
                {25.99, 54.99, 129.99}
        };

        return IntStream.rangeClosed(1, count)
                .mapToObj(id -> {
                    int catIdx = random.nextInt(categories.length);
                    int prodIdx = random.nextInt(productsByCategory[catIdx].length);
                    String customer = customers[random.nextInt(customers.length)];
                    int quantity = 1 + random.nextInt(5);
                    double unitPrice = pricesByCategory[catIdx][prodIdx];
                    Order.Status status = random.nextInt(100) < 75
                            ? Order.Status.COMPLETED
                            : Order.Status.PENDING;

                    return new Order(
                            id,
                            customer,
                            categories[catIdx],
                            productsByCategory[catIdx][prodIdx],
                            quantity,
                            unitPrice,
                            status
                    );
                })
                .toList();
    }
}
