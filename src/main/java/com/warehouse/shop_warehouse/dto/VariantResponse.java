package com.warehouse.shop_warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class VariantResponse {
    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private Integer stock;
}