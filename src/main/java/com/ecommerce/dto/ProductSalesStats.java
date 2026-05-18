package com.ecommerce.dto;

public interface ProductSalesStats {
    Long getProductId();
    String getProductName();
    Long getTotalQuantitySold();
    Long getTotalRevenue();
}