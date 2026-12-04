package com.hcl.assessment4;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * Immutable line item in a customer invoice.
 */
public record OrderItem(String sku, String name, double unitPrice, int quantity) {

    public OrderItem {
        Validate.isTrue(StringUtils.isNotBlank(sku), "SKU must not be blank.");
        Validate.isTrue(StringUtils.isNotBlank(name), "Item name must not be blank.");
        Validate.isTrue(unitPrice > 0.0, "Unit price must be positive.");
        Validate.isTrue(quantity > 0, "Quantity must be greater than zero.");

        sku = StringUtils.upperCase(StringUtils.trimToEmpty(sku));
        name = StringUtils.normalizeSpace(name);
    }

    public double lineTotal() {
        return unitPrice * quantity;
    }
}
