package com.hcl.filter;

/**
 * Simple Product model used by the Product Filter Engine.
 */
public class Product {
    private final String name;
    private final String category;
    private final double price;
    private final boolean inStock;

    /**
     * No-arg constructor used by Supplier&lt;Product&gt; via constructor reference (Product::new).
     */
    public Product() {
        this("Default Product", "General", 0.0, false);
    }

    public Product(String name, String category, double price, boolean inStock) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.inStock = inStock;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isInStock() {
        return inStock;
    }

    public Product withTenPercentDiscount() {
        return new Product(name, category, price * 0.90, inStock);
    }

    public String toSummary() {
        return String.format("%s (%s) - $%.2f [%s]",
                name, category, price, inStock ? "In Stock" : "Out of Stock");
    }

    @Override
    public String toString() {
        return toSummary();
    }
}
