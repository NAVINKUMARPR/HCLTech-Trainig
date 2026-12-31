package com.hcl.solid.model;

import java.math.BigDecimal;

public record OrderRequest(String orderId, String customerEmail, BigDecimal amount) {
}
