package com.hcl.shapeinvoice;

import java.util.List;

/**
 * Day 17: Shape & Invoice Lab demonstrating Java 17/21 language features.
 */
public class ShapeInvoiceLabApp {

    public static void main(String[] args) {
        System.out.println("=== 1. Sealed Shape + Exhaustive Pattern-Matching Switch ===");
        List<Shape> shapes = List.of(
                new Circle(5.0),
                new Rectangle(4.0, 6.0),
                new Triangle(3.0, 8.0)
        );
        for (Shape shape : shapes) {
            System.out.printf("%-28s -> Area = %.2f%n", shape, calculateArea(shape));
        }

        System.out.println("\n=== 2. Clean User Input with strip() & isBlank() ===");
        String rawName = "   Aarav Sharma   ";
        String rawNotes = "   \u2005   "; // contains Unicode whitespace
        String cleanName = cleanInput(rawName, "Valued Customer");
        String cleanNotes = cleanInput(rawNotes, "No special delivery notes");
        System.out.println("Cleaned Name : '" + cleanName + "'");
        System.out.println("Cleaned Notes: '" + cleanNotes + "'");

        System.out.println("\n=== 3. Invoice Email Template (Text Block) ===");
        String invoiceEmail = buildInvoiceEmail(cleanName, "INV-2026-017", 2499.50, cleanNotes);
        System.out.println(invoiceEmail);

        System.out.println("=== 4. Unmodifiable List.of() -> UnsupportedOperationException ===");
        try {
            shapes.add(new Circle(2.0));
        } catch (UnsupportedOperationException ex) {
            System.out.println("Caught expected exception: " + ex.getClass().getName()
                    + " (List.of creates an unmodifiable list)");
        }
    }

    /**
     * Exhaustive switch over sealed Shape (no default branch needed).
     */
    public static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle(double r) -> Math.PI * r * r;
            case Rectangle(double w, double h) -> w * h;
            case Triangle(double b, double h) -> 0.5 * b * h;
        };
    }

    /**
     * Strips Unicode leading/trailing whitespace and falls back if blank.
     */
    public static String cleanInput(String input, String fallback) {
        if (input == null || input.isBlank()) {
            return fallback;
        }
        return input.strip();
    }

    /**
     * Builds an invoice email using a Java Text Block.
     */
    public static String buildInvoiceEmail(String customerName, String invoiceId, double amount, String notes) {
        return """
                Subject: Invoice %s - Payment Confirmation

                Hello %s,

                Thank you for your order! Here are your invoice summary details:
                  - Invoice ID : %s
                  - Total Paid : Rs. %.2f
                  - Notes      : %s

                Regards,
                Billing Team
                """.formatted(invoiceId, customerName, invoiceId, amount, notes);
    }
}
