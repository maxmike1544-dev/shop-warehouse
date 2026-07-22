package com.warehouse.shop_warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class ItemResponse {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private List<VariantResponse> variants;
}