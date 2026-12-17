import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Day 24: 3 Java Stream Pipelines verified against a known-answer test dataset.
 * Run:
 *   javac StreamPipelinesLab.java
 *   java StreamPipelinesLab
 */
public class StreamPipelinesLab {

    record Order(int id, String customerEmail, String city, String category,
                 String status, double amount) {}

    // Test dataset with hand-calculated expected answers
    private static final List<Order> TEST_ORDERS = List.of(
            new Order(1, "alice@mail.com", "Chennai",   "Electronics", "DELIVERED", 1200.00),
            new Order(2, "alice@mail.com", "Chennai",   "Books",       "DELIVERED", 1500.00),
            new Order(3, "bob@mail.com",   "Bengaluru", "Electronics", "DELIVERED",  800.00),
            new Order(4, "carol@mail.com", "Bengaluru", "Books",       "CANCELLED", 2000.00),
            new Order(5, "dave@mail.com",  "Chennai",   "Electronics", "DELIVERED", 1000.00)
    );

    // Pipeline 1: Total DELIVERED revenue per category, sorted descending by revenue
    public static Map<String, Double> revenueByCategory(List<Order> orders) {
        return orders.stream()
                .filter(o -> "DELIVERED".equals(o.status()))
                .collect(Collectors.groupingBy(
                        Order::category,
                        Collectors.summingDouble(Order::amount)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    // Pipeline 2: Distinct customer emails with any DELIVERED order >= 1000.00, sorted A-Z
    public static List<String> highValueCustomerEmails(List<Order> orders, double minAmount) {
        return orders.stream()
                .filter(o -> "DELIVERED".equals(o.status()))
                .filter(o -> o.amount() >= minAmount)
                .map(Order::customerEmail)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    // Pipeline 3: Average DELIVERED order amount per city, rounded to 2 decimal places
    public static Map<String, Double> avgOrderByCity(List<Order> orders) {
        return orders.stream()
                .filter(o -> "DELIVERED".equals(o.status()))
                .collect(Collectors.groupingBy(
                        Order::city,
                        Collectors.collectingAndThen(
                                Collectors.averagingDouble(Order::amount),
                                avg -> Math.round(avg * 100.0) / 100.0)));
    }

    private static <T> void verify(String name, T expected, T actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(name + " FAILED! Expected=" + expected + " Actual=" + actual);
        }
        System.out.println("[PASS] " + name + " -> " + actual);
    }

    public static void main(String[] args) {
        // Known Answer 1: Electronics = 1200 + 800 + 1000 = 3000.0, Books = 1500.0 (Carol CANCELLED ignored)
        Map<String, Double> expectedRevenue = new LinkedHashMap<>();
        expectedRevenue.put("Electronics", 3000.0);
        expectedRevenue.put("Books", 1500.0);
        verify("Pipeline 1 (Delivered Revenue by Category)",
                expectedRevenue, revenueByCategory(TEST_ORDERS));

        // Known Answer 2: alice@mail.com (1200 & 1500 -> distinct once), dave@mail.com (1000)
        List<String> expectedEmails = List.of("alice@mail.com", "dave@mail.com");
        verify("Pipeline 2 (Distinct High-Value Customers)",
                expectedEmails, highValueCustomerEmails(TEST_ORDERS, 1000.0));

        // Known Answer 3: Chennai = (1200 + 1500 + 1000) / 3 = 1233.33, Bengaluru = 800.0
        Map<String, Double> expectedAvg = Map.of(
                "Chennai", 1233.33,
                "Bengaluru", 800.0);
        verify("Pipeline 3 (Average Delivered Order by City)",
                expectedAvg, avgOrderByCity(TEST_ORDERS));
    }
}
